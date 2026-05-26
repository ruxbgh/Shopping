package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.RoomShoppingItem
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ShoppingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

// Memory friendly generator for cool syncing room codes
fun generateMemorableGroupCode(): String {
    val adjectives = listOf("CASA", "BUCATARIE", "MASA", "FAMILIE", "FRIGIDER", "CUPTOR", "CAMARA", "FARMEC", "SAGE", "CEAI")
    val nouns = listOf("VERDE", "BUNA", "CALDA", "DULCE", "MARE", "NOUA", "COZY", "UNIT", "VITAL", "CURATA")
    val number = (100..999).random()
    return "${adjectives.random()}-${nouns.random()}-$number"
}

// Customized category background and text tokens
fun getCategoryColor(category: String, isDark: Boolean): Color {
    val lightColor = when (category) {
        "Fructe și Legume" -> Color(0xFFC8E6C9)
        "Produse Lactate" -> Color(0xFFEADDFF)
        "Alimente" -> Color(0xFFFEEBCC)
        "Băuturi" -> Color(0xFFD2E3FC)
        "Curățenie" -> Color(0xFFFFF9C4)
        "Igienă Personală" -> Color(0xFFF8CECC)
        "Cosmetice" -> Color(0xFFFCE4EC)
        "Casă" -> Color(0xFFE8F1F5)
        else -> Color(0xFFECEFF1)
    }
    val darkColor = when (category) {
        "Fructe și Legume" -> Color(0xFF1E3A27)
        "Produse Lactate" -> Color(0xFF4F378B)
        "Alimente" -> Color(0xFF8A5D3B)
        "Băuturi" -> Color(0xFF1A3D63)
        "Curățenie" -> Color(0xFF5E4B07)
        "Igienă Personală" -> Color(0xFF6F1722)
        "Cosmetice" -> Color(0xFF5C1E3C)
        "Casă" -> Color(0xFF322144)
        else -> Color(0xFF2E3336)
    }
    return if (isDark) darkColor else lightColor
}

fun getCategoryOnColor(category: String, isDark: Boolean): Color {
    val lightColor = when (category) {
        "Fructe și Legume" -> Color(0xFF1B5E20)
        "Produse Lactate" -> Color(0xFF21005D)
        "Alimente" -> Color(0xFF5C3806)
        "Băuturi" -> Color(0xFF163E6E)
        "Curățenie" -> Color(0xFF5E4B07)
        "Igienă Personală" -> Color(0xFF7B1FA2)
        "Cosmetice" -> Color(0xFF880E4F)
        "Casă" -> Color(0xFF1A237E)
        else -> Color(0xFF37474F)
    }
    val darkColor = when (category) {
        "Fructe și Legume" -> Color(0xFFA5D6A7)
        "Produse Lactate" -> Color(0xFFD0BCFF)
        "Alimente" -> Color(0xFFFFCC80)
        "Băuturi" -> Color(0xFF9EC1F5)
        "Curățenie" -> Color(0xFFFFF59D)
        "Igienă Personală" -> Color(0xFFF48FB1)
        "Cosmetice" -> Color(0xFFFCA5A5)
        "Casă" -> Color(0xFF9FA8DA)
        else -> Color(0xFFB0BEC5)
    }
    return if (isDark) darkColor else lightColor
}

val ALL_CATEGORIES = listOf(
    "Fructe și Legume",
    "Produse Lactate",
    "Alimente",
    "Băuturi",
    "Curățenie",
    "Igienă Personală",
    "Cosmetice",
    "Casă",
    "Altele"
)
val UNITS = listOf("buc", "kg", "litru", "pachet", "g", "sticle")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: ShoppingViewModel = viewModel()) {
    val activeItems by viewModel.activeItems.collectAsStateWithLifecycle()
    val familyCode by viewModel.familyCode.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isDark = isSystemInDarkTheme()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Lista, 1 = Istoric, 2 = Sincronizare / Setari
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<RoomShoppingItem?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Professional Polish Basket Icon Indicator
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.List,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Lista Familiei",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (familyCode.isBlank()) {
                                                    Color.Gray
                                                } else if (syncError != null) {
                                                    Color(0xFFFFB300) // yellow/amber
                                                } else {
                                                    Color(0xFF4CAF50) // green
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (familyCode.isBlank()) {
                                            "Mod local"
                                        } else if (isSyncing) {
                                            "Actualizare..."
                                        } else if (syncError != null) {
                                            "Fără conexiune"
                                        } else {
                                            "Sincronizat"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }

                        // Family overlapping avatars (M, A, P) from the design specification
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-10).dp),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD0BCFF))
                                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "M",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF21005D)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEADDFF))
                                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "A",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF21005D)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF7D5260))
                                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "P",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                },
                actions = {
                    if (familyCode.isNotBlank()) {
                        IconButton(
                            onClick = {
                                viewModel.syncNow()
                                Toast.makeText(context, "Se sincronizează...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("sync_now_button_top")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Sincronizează",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Informații",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (activeTab == 0) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("add_item_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Adaugă articol")
                }
            }
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Cumpărături") },
                    label = { Text("Listă") }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Istoric") },
                    label = { Text("Istoric") }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Sincronizare") },
                    label = { Text("Familie") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Warning bar if we have network errors
            if (familyCode.isNotBlank() && syncError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(vertical = 6.dp, horizontal = 16.dp)
                ) {
                    Text(
                        text = syncError ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Screen tabs content
            when (activeTab) {
                0 -> ShoppingListTab(
                    items = activeItems,
                    categoryFilter = categoryFilter,
                    onFilterChange = { viewModel.setCategoryFilter(it) },
                    onItemCheckedChange = { id, checked -> viewModel.toggleCheckStatus(id, checked) },
                    onItemClick = { editingItem = it },
                    onItemDelete = { viewModel.deleteItem(it) },
                    userName = userName,
                    isDark = isDark,
                    onSuggestionClick = { name, category -> viewModel.quickAddSuggestion(name, category) },
                    getPurchaseFrequency = { viewModel.getPurchaseFrequency(it) }
                )
                1 -> CacheHistoryTab(
                    items = activeItems,
                    onToggleActive = { id, checked -> viewModel.toggleCheckStatus(id, checked) },
                    onDelete = { viewModel.deleteItem(it) },
                    isDark = isDark,
                    getPurchaseFrequency = { viewModel.getPurchaseFrequency(it) }
                )
                2 -> SyncSettingsTab(
                    familyCode = familyCode,
                    userName = userName,
                    onSaveUser = { viewModel.setUserName(it) },
                    onJoinGroup = { viewModel.setFamilyCode(it) },
                    onLeaveGroup = { viewModel.leaveFamilyGroup() },
                    clipboardManager = clipboardManager,
                    context = context
                )
            }
        }
    }

    // Modal dialog for ADDING item
    if (showAddDialog) {
        AddOrEditItemDialog(
            titleLabel = "Adaugă Articol",
            userName = userName,
            onSave = { name, category, quantity, unit ->
                viewModel.addNewItem(name, category, quantity, unit)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
            isDark = isDark
        )
    }

    // Modal dialog for EDITING item
    editingItem?.let { item ->
        AddOrEditItemDialog(
            titleLabel = "Editează Articol",
            userName = userName,
            initialItem = item,
            onSave = { name, category, quantity, unit ->
                viewModel.editItem(
                    item.copy(
                        name = name,
                        category = category,
                        quantity = quantity,
                        unit = unit
                    )
                )
                editingItem = null
            },
            onDismiss = { editingItem = null },
            isDark = isDark
        )
    }

    // Informational Help popup
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Am înțeles")
                }
            },
            title = { Text("Cum funcționează?", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Această aplicație vă permite să colaborați cu membrii familiei la gestionarea necesităților casei.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "📱 Modul Local: Toate articolele sunt stocate în mod sigur în baza de date locală (offline).",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "🔗 Sincronizare în Timp Real: Generați sau introduceți un Cod de Familie comun (de ex. 'CASA-COZY-413'). Orice membru care folosește același cod va vedea, adăuga și bifa aceleași produse în timp real!",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "✍️ Cine cumpără? Configurați-vă numele în rubrica Familie pentru ca ceilalți să poată vedea cine a adăugat sau achiziționat fiecare produs.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "🏪 Istoric & Re-adăugare rapidă: Produsele bifate trec în Istoric pentru a putea fi adăugate din nou în listă cu un singur click, fără a le rescrie complet.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        )
    }
}

// FIRST TAB: The active shopping list layout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListTab(
    items: List<RoomShoppingItem>,
    categoryFilter: String,
    onFilterChange: (String) -> Unit,
    onItemCheckedChange: (String, Boolean) -> Unit,
    onItemClick: (RoomShoppingItem) -> Unit,
    onItemDelete: (String) -> Unit,
    userName: String,
    isDark: Boolean,
    onSuggestionClick: (String, String) -> Unit,
    getPurchaseFrequency: (String) -> Int
) {
    val activeList = items.filter { !it.isChecked }
    val checkedList = items.filter { it.isChecked }
    
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    // Aggregate category counts for the header badge info
    val categoryCounts = remember(items) {
        items.groupingBy { it.category }.eachCount()
    }

    val filteredActive = if (categoryFilter == "Toate") {
        activeList
    } else {
        activeList.filter { it.category == categoryFilter }
    }.let { list ->
        if (searchQuery.isBlank()) list else list.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val filteredChecked = if (categoryFilter == "Toate") {
        checkedList
    } else {
        checkedList.filter { it.category == categoryFilter }
    }.let { list ->
        if (searchQuery.isBlank()) list else list.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val smartSuggestions = remember(items) {
        val defaultSuggests = listOf(
            Pair("Lapte", "Produse Lactate"),
            Pair("Brânză", "Produse Lactate"),
            Pair("Iaurt", "Produse Lactate"),
            Pair("Unt", "Produse Lactate"),
            Pair("Mere", "Fructe și Legume"),
            Pair("Banane", "Fructe și Legume"),
            Pair("Roșii", "Fructe și Legume"),
            Pair("Castraveți", "Fructe și Legume"),
            Pair("Pâine", "Alimente"),
            Pair("Ouă", "Alimente"),
            Pair("Apă Plată", "Băuturi"),
            Pair("Cafea", "Băuturi"),
            Pair("Hârtie igienică", "Igienă Personală"),
            Pair("Săpun", "Igienă Personală"),
            Pair("Pastă de dinți", "Igienă Personală"),
            Pair("Detergent", "Curățenie"),
            Pair("Saci menajeri", "Curățenie")
        )

        val historicalItems = items.map { Pair(it.name.trim(), it.category) }.distinctBy { it.first.lowercase() }
        
        (defaultSuggests + historicalItems)
            .distinctBy { it.first.lowercase() }
            .map { pair ->
                val freq = getPurchaseFrequency(pair.first)
                val score = freq * 10 + (if (defaultSuggests.any { it.first.lowercase() == pair.first.lowercase() }) 1 else 0)
                Triple(pair.first, pair.second, score)
            }
            .sortedByDescending { it.third }
            .map { Pair(it.first, it.second) }
            .take(12)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search text outlined field
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Caută sau adaugă rapid...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Caută", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Șterge", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
            )
        )

        // Intelligent Suggestive row helper
        Text(
            text = "✨ Sugestii Inteligente",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 22.dp, top = 8.dp, bottom = 2.dp)
        )
        
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val visibleSuggestions = if (searchQuery.isBlank()) {
                smartSuggestions
            } else {
                smartSuggestions.filter { it.first.contains(searchQuery, ignoreCase = true) }
            }
            
            if (visibleSuggestions.isEmpty() && searchQuery.isNotBlank()) {
                item {
                    InputChip(
                        selected = false,
                        onClick = {
                            onSuggestionClick(searchQuery, "Alimente")
                            android.widget.Toast.makeText(context, "Produs adăugat: $searchQuery", android.widget.Toast.LENGTH_SHORT).show()
                            searchQuery = ""
                        },
                        label = { Text("Adaugă rapid: \"$searchQuery\"") },
                        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            } else if (visibleSuggestions.isEmpty() && searchQuery.isBlank()) {
                item {
                    Text(
                        text = "Fără sugestii momentan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            } else {
                items(visibleSuggestions) { (name, category) ->
                    val frequency = getPurchaseFrequency(name)
                    val labelText = if (frequency > 0) "$name ($frequency)" else name
                    
                    SuggestionChip(
                        onClick = {
                            onSuggestionClick(name, category)
                            android.widget.Toast.makeText(context, "Produs adăugat: $name", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        label = { Text(labelText) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Adaugă $name",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                }
            }
        }

        // Categories Horizontal Filter Chips
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val count = items.size
                    FilterChip(
                        selected = categoryFilter == "Toate",
                        onClick = { onFilterChange("Toate") },
                        label = { Text("Toate ($count)", fontWeight = FontWeight.Bold) }
                    )
                }
                items(ALL_CATEGORIES) { cat ->
                    val count = categoryCounts[cat] ?: 0
                    val isSelected = categoryFilter == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterChange(cat) },
                        label = { Text("$cat ($count)", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = getCategoryColor(cat, isDark),
                            selectedLabelColor = getCategoryOnColor(cat, isDark)
                        )
                    )
                }
            }
        }

        // List display scrolling window
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🛒",
                        fontSize = 48.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        text = "Lista este goală!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Apasă pe butonul '+' de jos pentru a adăuga produse necesare casei tale.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Section 1: Active Needs (To Buy)
                if (filteredActive.isNotEmpty()) {
                    Text(
                        text = "Necesare (${filteredActive.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    filteredActive.forEach { item ->
                        ShoppingItemCard(
                            item = item,
                            onCheckedChange = { checked -> onItemCheckedChange(item.id, checked) },
                            onItemClick = { onItemClick(item) },
                            onDelete = { onItemDelete(item.id) },
                            isDark = isDark
                        )
                    }
                }

                // Divider and Section 2: Already Checked Items (In the Cart)
                if (filteredChecked.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "În Coș (${filteredChecked.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    filteredChecked.forEach { item ->
                        ShoppingItemCard(
                            item = item,
                            onCheckedChange = { checked -> onItemCheckedChange(item.id, checked) },
                            onItemClick = { onItemClick(item) },
                            onDelete = { onItemDelete(item.id) },
                            isDark = isDark
                        )
                    }
                }

                // If filter is active and empty but total items represent something
                if (filteredActive.isEmpty() && filteredChecked.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Niciun produs găsit.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// SECOND TAB: History Tab to quickly re-add or clear history
@Composable
fun CacheHistoryTab(
    items: List<RoomShoppingItem>,
    onToggleActive: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    isDark: Boolean,
    getPurchaseFrequency: (String) -> Int
) {
    val checkedHistory = items.filter { it.isChecked }
    val context = LocalContext.current

    // Aggregate items that have been purchased at least once
    val frequentItems = remember(items) {
        items.map { it.name.trim() }
            .distinctBy { it.lowercase() }
            .map { name ->
                val freq = getPurchaseFrequency(name)
                val itemRef = items.find { it.name.trim().lowercase() == name.lowercase() }
                Pair(itemRef, freq)
            }
            .filter { it.second > 0 && it.first != null }
            .sortedByDescending { it.second }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Istoric & Cumpărări Frecvente",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Produsele cumpărate anterior și topul achizițiilor tale frecvente.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))

        // Display beautiful purchase statistics chart row
        if (frequentItems.isNotEmpty()) {
            Text(
                text = "📊 Top Achiziții Frecvente",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(frequentItems) { (item, freq) ->
                    if (item != null) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clickable {
                                    onToggleActive(item.id, false)
                                    android.widget.Toast.makeText(context, "Produs repus în listă!", android.widget.Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = freq.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "cumpărări",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (checkedHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nu există produse în istoric încă. Odată ce bifați un produs din listă, el va apărea aici.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                checkedHistory.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.61f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(getCategoryColor(item.category, isDark))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = item.category,
                                            fontSize = 10.sp,
                                            color = getCategoryOnColor(item.category, isDark),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${item.quantity} ${item.unit}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row {
                                // Add back to active list button
                                IconButton(
                                    onClick = { onToggleActive(item.id, false) },
                                    modifier = Modifier.testTag("readd_item_button_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Pune înapoi în listă",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                // Hard delete permanent
                                IconButton(
                                    onClick = { onDelete(item.id) },
                                    modifier = Modifier.testTag("history_delete_button_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Șterge definitiv",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// THIRD TAB: Profile settings, group key joining/creating
@Composable
fun SyncSettingsTab(
    familyCode: String,
    userName: String,
    onSaveUser: (String) -> Unit,
    onJoinGroup: (String) -> Unit,
    onLeaveGroup: () -> Unit,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context
) {
    var editUserText by remember { mutableStateOf(userName) }
    var editCodeText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Name Customization Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Profilul Tău",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Numele tău va apărea în dreptul cumpărăturilor făcute sau propuse de tine.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = editUserText,
                        onValueChange = { editUserText = it },
                        label = { Text("Numele tău") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("user_name_input"),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSaveUser(editUserText)
                            Toast.makeText(context, "Nume salvat: $editUserText", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("save_user_name_button")
                    ) {
                        Text("Salvează")
                    }
                }
            }
        }

        // Family Connect Code Management Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Sincronizare în Familie",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (familyCode.isBlank()) {
                    // Scenario A: OFFLINE MODE
                    Text(
                        text = "În prezent folosiți aplicația doar local. Pentru a partaja lista în timp real cu soția, soțul sau copiii, generați sau introduceți un Cod de Familie comun.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "A) Am primit deja un cod de la familie:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = editCodeText,
                            onValueChange = { editCodeText = it },
                            label = { Text("Cod Familie de aderat") },
                            singleLine = true,
                            placeholder = { Text("De ex. MARASELI-CALD-751") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("family_code_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (editCodeText.isNotBlank()) {
                                    onJoinGroup(editCodeText)
                                    Toast.makeText(context, "V-ați conectat la grupul $editCodeText", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Vă rugăm introduceți un cod valid!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("save_family_code_button")
                        ) {
                            Text("Aderă")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "B) Sunt primul membru. Creez eu lista:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val code = generateMemorableGroupCode()
                            onJoinGroup(code)
                            Toast.makeText(context, "Grup creat: $code", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_random_code_button")
                    ) {
                        Text("Generează Cod de Familie Nou")
                    }
                } else {
                    // Scenario B: ACTIVE FAMILY SHARED GROUP
                    Text(
                        text = "Sunteți conectat și sincronizați listele!",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Trimiteți codul de mai jos membrilor familiei voastre. Aceștia trebuie să instaleze aplicația, să meargă la secțiunea 'Familie' și să introducă acest cod exact:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Stylized big text box of Code
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = familyCode,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(familyCode))
                                    Toast.makeText(context, "Cod copiat în clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                contentPadding = ButtonDefaults.ContentPadding
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copiază Codul", fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    OutlinedButton(
                        onClick = {
                            onLeaveGroup()
                            Toast.makeText(context, "Ați părăsit grupul. S-a revenit la modul offline.", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("leave_family_group_button")
                    ) {
                        Text("Părăsește grupul familiei")
                    }
                }
            }
        }
    }
}

// Card representing elements
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShoppingItemCard(
    item: RoomShoppingItem,
    onCheckedChange: (Boolean) -> Unit,
    onItemClick: () -> Unit,
    onDelete: () -> Unit,
    isDark: Boolean
) {
    val containerBg = if (item.isChecked) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val cardModifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 5.dp)
        .clickable { onItemClick() }
        .then(
            if (!item.isChecked) {
                Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(16.dp)
                )
            } else {
                Modifier
            }
        )

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.isChecked) 0.dp else 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerBg
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Interactive M3 Checkbox
                Checkbox(
                    checked = item.isChecked,
                    onCheckedChange = { onCheckedChange(it) },
                    modifier = Modifier
                        .testTag("item_checkbox_${item.id}")
                        .size(48.dp) // Minimum touch size
                )
                Spacer(modifier = Modifier.width(6.dp))

                Column {
                    // Strike through of word if already bought
                    Text(
                        text = item.name,
                        fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Bold,
                        fontSize = 16.sp,
                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (item.isChecked) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Color styled Category badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(getCategoryColor(item.category, isDark))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.category,
                                fontSize = 10.sp,
                                color = getCategoryOnColor(item.category, isDark),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Quantity tag info
                        Text(
                            text = "${item.quantity} ${item.unit}",
                            fontSize = 11.sp,
                            color = if (item.isChecked) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        // Little metadata displaying who requested/added it which builds family cooperation
                        Text(
                            text = "• de către ${item.addedBy}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // Controls edit + delete
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onItemClick() },
                    modifier = Modifier.testTag("item_edit_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editează",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }
                IconButton(
                    onClick = { onDelete() },
                    modifier = Modifier.testTag("item_delete_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Șterge",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}

// Pop dialog sheet for complete actions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditItemDialog(
    titleLabel: String,
    userName: String,
    initialItem: RoomShoppingItem? = null,
    onSave: (String, String, Double, String) -> Unit,
    onDismiss: () -> Unit,
    isDark: Boolean
) {
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Alimente") }
    var quantityText by remember { mutableStateOf(initialItem?.quantity?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "1") }
    var unit by remember { mutableStateOf(initialItem?.unit ?: "buc") }

    val scrollState = rememberScrollState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = titleLabel,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Input Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nume produs (de ex. Lapte, Pâine, etc.)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_item_title_input")
                )

                // Category selection scroll
                Text(
                    text = "Categorie:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(ALL_CATEGORIES) { cat ->
                        val isSelected = category == cat
                        val colorToken = if (isSelected) {
                            getCategoryColor(cat, isDark)
                        } else {
                            Color.Transparent
                        }
                        val borderMod = if (isSelected) {
                            Modifier.background(colorToken, shape = RoundedCornerShape(8.dp))
                        } else {
                            Modifier
                                .background(Color.Transparent)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                        }

                        Box(
                            modifier = borderMod
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) getCategoryOnColor(cat, isDark) else MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Quantity and Unit Row Input with Quick Controls (+/-)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Numerical field count
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = "Cantitate:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Minus button
                            OutlinedIconButton(
                                onClick = {
                                    val currentNum = quantityText.toDoubleOrNull() ?: 1.0
                                    val newVal = if (currentNum > 1.0) currentNum - 1.0 else 0.5
                                    quantityText = if (newVal % 1.0 == 0.0) newVal.toInt().toString() else newVal.toString()
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedTextField(
                                value = quantityText,
                                onValueChange = { quantityText = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .height(52.dp),
                                textStyle = LocalTextStyle.current.copy(
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )
                            )

                            // Plus button
                            OutlinedIconButton(
                                onClick = {
                                    val currentNum = quantityText.toDoubleOrNull() ?: 1.0
                                    val newVal = currentNum + 1.0
                                    quantityText = if (newVal % 1.0 == 0.0) newVal.toInt().toString() else newVal.toString()
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Unit field
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Unitate:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        // Selected unit status display
                        var showDropdown by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                .clickable { showDropdown = true }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(text = unit, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            DropdownMenu(
                                expanded = showDropdown,
                                onDismissRequest = { showDropdown = false }
                            ) {
                                UNITS.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text(u) },
                                        onClick = {
                                            unit = u
                                            showDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom actions confirmation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Anulează", color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val qtyDouble = quantityText.toDoubleOrNull() ?: 1.0
                                onSave(name, category, qtyDouble, unit)
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.testTag("add_item_submit_button")
                    ) {
                        Text("Salvează")
                    }
                }
            }
        }
    }
}
