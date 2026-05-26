package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RoomShoppingItem
import com.example.data.local.ShoppingDatabase
import com.example.data.network.ShoppingSyncApi
import com.example.data.repository.ShoppingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ShoppingDatabase.getDatabase(application)
    private val syncApi = ShoppingSyncApi.create()
    private val repository = ShoppingRepository(database.shoppingDao(), syncApi)

    private val sharedPrefs = application.getSharedPreferences("shopping_family_prefs", Context.MODE_PRIVATE)

    private val syncMutex = Mutex()
    private var pendingSyncNeeded = false

    // Flow of active items to feed Compose UI
    val activeItems: StateFlow<List<RoomShoppingItem>> = repository.activeItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _familyCode = MutableStateFlow(sharedPrefs.getString("family_code", "") ?: "")
    val familyCode: StateFlow<String> = _familyCode.asStateFlow()

    private val _userName = MutableStateFlow(sharedPrefs.getString("user_name", "Membru") ?: "Membru")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _categoryFilter = MutableStateFlow("Toate")
    val categoryFilter: StateFlow<String> = _categoryFilter.asStateFlow()

    private var syncJob: Job? = null

    init {
        startAutoSync()
    }

    fun setUserName(name: String) {
        val cleanName = name.trim().ifEmpty { "Membru" }
        _userName.value = cleanName
        sharedPrefs.edit().putString("user_name", cleanName).apply()
    }

    fun setFamilyCode(code: String) {
        val cleanCode = code.trim().uppercase()
        _familyCode.value = cleanCode
        sharedPrefs.edit().putString("family_code", cleanCode).apply()
        
        // Pull latest updates immediately upon changing the family code
        syncNow()
        
        // Re-initialize Background Real-Time Polling for new group
        startAutoSync()
    }

    fun setCategoryFilter(category: String) {
        _categoryFilter.value = category
    }

    fun getPurchaseFrequency(itemName: String): Int {
        val cleanName = itemName.trim().lowercase()
        return sharedPrefs.getInt("freq_$cleanName", 0)
    }

    fun incrementPurchaseFrequency(itemName: String) {
        val cleanName = itemName.trim().lowercase()
        if (cleanName.isEmpty()) return
        val currentCount = sharedPrefs.getInt("freq_$cleanName", 0)
        sharedPrefs.edit().putInt("freq_$cleanName", currentCount + 1).apply()
    }

    fun quickAddSuggestion(name: String, category: String) {
        viewModelScope.launch {
            val normalizedName = name.trim()
            val newItem = RoomShoppingItem(
                id = UUID.randomUUID().toString(),
                name = normalizedName,
                category = category,
                quantity = 1.0,
                unit = "buc",
                isChecked = false,
                addedBy = _userName.value,
                lastUpdated = System.currentTimeMillis()
            )
            repository.addItem(newItem)
            syncNow()
        }
    }

    fun addNewItem(name: String, category: String, quantity: Double, unit: String) {
        viewModelScope.launch {
            val newItem = RoomShoppingItem(
                id = UUID.randomUUID().toString(),
                name = name.trim().ifEmpty { "Articol fără nume" },
                category = category,
                quantity = if (quantity <= 0) 1.0 else quantity,
                unit = unit,
                isChecked = false,
                addedBy = _userName.value,
                lastUpdated = System.currentTimeMillis()
            )
            repository.addItem(newItem)
            syncNow()
        }
    }

    fun toggleCheckStatus(id: String, isChecked: Boolean) {
        viewModelScope.launch {
            if (isChecked) {
                // Find item currently to get its name and increment purchase frequency
                activeItems.value.find { it.id == id }?.let { item ->
                    if (!item.isChecked) {
                        incrementPurchaseFrequency(item.name)
                    }
                }
            }
            repository.updateCheckStatus(id, isChecked)
            syncNow()
        }
    }

    fun editItem(item: RoomShoppingItem) {
        viewModelScope.launch {
            val updated = item.copy(lastUpdated = System.currentTimeMillis())
            repository.updateItem(updated)
            syncNow()
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            repository.softDelete(id)
            syncNow()
        }
    }

    fun syncNow() {
        val currentCode = _familyCode.value
        if (currentCode.isBlank()) {
            _syncError.value = null
            return
        }

        viewModelScope.launch {
            if (syncMutex.isLocked) {
                pendingSyncNeeded = true
                return@launch
            }

            syncMutex.withLock {
                _isSyncing.value = true
                _syncError.value = null
                try {
                    var result = repository.syncWithCloud(currentCode)
                    if (result.isSuccess) {
                        _syncError.value = null
                    } else {
                        _syncError.value = "Mod offline (se va sincroniza la reconectare)"
                    }

                    // Process any pending coalesced database synchronization triggers sequentially
                    while (pendingSyncNeeded) {
                        pendingSyncNeeded = false
                        result = repository.syncWithCloud(currentCode)
                        if (result.isSuccess) {
                            _syncError.value = null
                        } else {
                            _syncError.value = "Mod offline (se va sincroniza la reconectare)"
                        }
                    }
                } finally {
                    _isSyncing.value = false
                }
            }
        }
    }

    private fun startAutoSync() {
        syncJob?.cancel()
        val currentCode = _familyCode.value
        if (currentCode.isNotBlank()) {
            syncJob = viewModelScope.launch {
                while (true) {
                    syncNow()
                    delay(12000) // Poll remote changes every 12 seconds
                }
            }
        }
    }

    fun leaveFamilyGroup() {
        syncJob?.cancel()
        _familyCode.value = ""
        sharedPrefs.edit().remove("family_code").apply()
        _syncError.value = null
        viewModelScope.launch {
            repository.clearAllLocal()
        }
    }

    override fun onCleared() {
        super.onCleared()
        syncJob?.cancel()
    }
}
