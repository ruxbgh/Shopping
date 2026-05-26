package com.example.data.repository

import com.example.data.local.RoomShoppingItem
import com.example.data.local.ShoppingDao
import com.example.data.network.CloudShoppingItem
import com.example.data.network.ShoppingSyncApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class ShoppingRepository(
    private val shoppingDao: ShoppingDao,
    private val syncApi: ShoppingSyncApi
) {
    val activeItemsFlow: Flow<List<RoomShoppingItem>> = shoppingDao.getAllActiveItemsFlow()

    suspend fun addItem(item: RoomShoppingItem) = withContext(Dispatchers.IO) {
        shoppingDao.insertOrUpdate(item)
    }

    suspend fun updateCheckStatus(id: String, isChecked: Boolean) = withContext(Dispatchers.IO) {
        shoppingDao.updateCheckStatus(id, isChecked, System.currentTimeMillis())
    }

    suspend fun softDelete(id: String) = withContext(Dispatchers.IO) {
        shoppingDao.softDeleteItem(id, System.currentTimeMillis())
    }

    suspend fun updateItem(item: RoomShoppingItem) = withContext(Dispatchers.IO) {
        shoppingDao.insertOrUpdate(item)
    }

    suspend fun clearAllLocal() = withContext(Dispatchers.IO) {
        shoppingDao.clearAll()
    }

    // 2-way delta-synchronization algorithm
    suspend fun syncWithCloud(groupId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Get all local items (including soft-deleted)
            val localItems = shoppingDao.getAllItemsWithDeleted()
            val localMap = localItems.associateBy { it.id }

            // 2. Fetch the corresponding group map from Firebase cloud
            val remoteMap = try {
                syncApi.getGroupItems(groupId) ?: emptyMap()
            } catch (e: Exception) {
                return@withContext Result.failure(e)
            }

            // 3. Resolve conflicts item-by-item using the latest lastUpdated timestamp
            val allIds = localMap.keys + remoteMap.keys
            val mergedList = mutableListOf<RoomShoppingItem>()
            val cloudUpdates = mutableMapOf<String, CloudShoppingItem>()

            for (id in allIds) {
                val local = localMap[id]
                val remote = remoteMap[id]

                val resolvedItem: RoomShoppingItem = when {
                    local != null && remote != null -> {
                        if (local.lastUpdated >= remote.lastUpdated) {
                            local
                        } else {
                            RoomShoppingItem(
                                id = remote.id,
                                name = remote.name,
                                category = remote.category,
                                quantity = remote.quantity,
                                unit = remote.unit,
                                isChecked = remote.isChecked,
                                addedBy = remote.addedBy,
                                lastUpdated = remote.lastUpdated,
                                isDeleted = remote.isDeleted
                            )
                        }
                    }
                    local != null && remote == null -> {
                        // Exists only locally, push to cloud
                        local
                    }
                    local == null && remote != null -> {
                        // Exists only on cloud, download locally
                        RoomShoppingItem(
                            id = remote.id,
                            name = remote.name,
                            category = remote.category,
                            quantity = remote.quantity,
                            unit = remote.unit,
                            isChecked = remote.isChecked,
                            addedBy = remote.addedBy,
                            lastUpdated = remote.lastUpdated,
                            isDeleted = remote.isDeleted
                        )
                    }
                    else -> continue
                }

                mergedList.add(resolvedItem)

                // Populate cloud update structure
                cloudUpdates[id] = CloudShoppingItem(
                    id = resolvedItem.id,
                    name = resolvedItem.name,
                    category = resolvedItem.category,
                    quantity = resolvedItem.quantity,
                    unit = resolvedItem.unit,
                    isChecked = resolvedItem.isChecked,
                    addedBy = resolvedItem.addedBy,
                    lastUpdated = resolvedItem.lastUpdated,
                    isDeleted = resolvedItem.isDeleted
                )
            }

            // 4. Update local Room cache
            if (mergedList.isNotEmpty()) {
                shoppingDao.insertOrUpdateAll(mergedList)
            }

            // 5. Push final merged dataset to cloud
            syncApi.updateGroupItems(groupId, cloudUpdates)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
