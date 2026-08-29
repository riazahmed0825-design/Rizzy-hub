package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiLock
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.WifiEntry
import com.example.ui.components.AddEditWifiSheet
import com.example.ui.components.ImportExportDialog
import com.example.ui.components.PasswordGeneratorSection
import com.example.ui.components.RouterGuideSection
import com.example.ui.components.SecurityAuditSection
import com.example.ui.components.WifiCard
import com.example.ui.components.WifiDetailDialog
import com.example.ui.components.WifiQrDialog
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Cyan500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Rose400
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.ImportExportMode
import com.example.ui.viewmodel.WifiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiDictionaryApp(
    viewModel: WifiViewModel = viewModel()
) {
    val allEntries by viewModel.allEntries.collectAsStateWithLifecycle()
    val filteredEntries by viewModel.filteredEntries.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()

    val selectedDetailEntry by viewModel.selectedEntryForDetail.collectAsStateWithLifecycle()
    val selectedQrEntry by viewModel.selectedEntryForQr.collectAsStateWithLifecycle()
    val isAddEditOpen by viewModel.isAddEditSheetOpen.collectAsStateWithLifecycle()
    val editingEntry by viewModel.editingEntry.collectAsStateWithLifecycle()
    val importExportMode by viewModel.importExportDialogState.collectAsStateWithLifecycle()
    val exportJsonText by viewModel.exportJsonText.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showTopMenu by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val categories = listOf("All", "Favorites", "Home", "Work", "Coffee Shop", "Travel", "IoT", "Public", "Other")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("wifi_dictionary_main_scaffold"),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Cyan500.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiLock,
                                contentDescription = null,
                                tint = Cyan400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "WiFi Dictionary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${allEntries.size} saved networks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.openAddEntry() },
                        modifier = Modifier.testTag("top_bar_add_network_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add network", tint = Cyan400)
                    }

                    Box {
                        IconButton(onClick = { showTopMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More")
                        }

                        DropdownMenu(
                            expanded = showTopMenu,
                            onDismissRequest = { showTopMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export Vault Backup (JSON)") },
                                leadingIcon = { Icon(Icons.Default.FileUpload, contentDescription = null) },
                                onClick = {
                                    showTopMenu = false
                                    viewModel.openExportDialog()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Import Backup") },
                                leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                                onClick = {
                                    showTopMenu = false
                                    viewModel.openImportDialog()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { viewModel.activeTab.value = 0 },
                    icon = { Icon(Icons.Default.Wifi, contentDescription = "Vault") },
                    label = { Text("Vault") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Cyan400.copy(alpha = 0.2f),
                        selectedIconColor = Cyan400,
                        selectedTextColor = Cyan400
                    ),
                    modifier = Modifier.testTag("nav_vault_tab")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { viewModel.activeTab.value = 1 },
                    icon = { Icon(Icons.Default.Casino, contentDescription = "Generator") },
                    label = { Text("Generator") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Cyan400.copy(alpha = 0.2f),
                        selectedIconColor = Cyan400,
                        selectedTextColor = Cyan400
                    ),
                    modifier = Modifier.testTag("nav_generator_tab")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { viewModel.activeTab.value = 2 },
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Audit") },
                    label = { Text("Audit") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Cyan400.copy(alpha = 0.2f),
                        selectedIconColor = Cyan400,
                        selectedTextColor = Cyan400
                    ),
                    modifier = Modifier.testTag("nav_audit_tab")
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { viewModel.activeTab.value = 3 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Guide") },
                    label = { Text("Router Guide") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Cyan400.copy(alpha = 0.2f),
                        selectedIconColor = Cyan400,
                        selectedTextColor = Cyan400
                    ),
                    modifier = Modifier.testTag("nav_guide_tab")
                )
            }
        },
        floatingActionButton = {
            if (activeTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.openAddEntry() },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add Wi-Fi") },
                    containerColor = Cyan400,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_network")
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_transition"
            ) { tab ->
                when (tab) {
                    0 -> {
                        // Dictionary Vault Tab
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Search Box
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.searchQuery.value = it },
                                placeholder = { Text("Search SSID, category, notes...") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = Cyan400
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Cyan400,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    focusedContainerColor = MaterialTheme.colorScheme.surface
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("search_text_field")
                            )

                            // Category Filter Chips Row
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { viewModel.selectedCategory.value = cat },
                                        label = {
                                            Text(
                                                text = if (cat == "Favorites") "★ Favorites" else cat,
                                                fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Cyan400.copy(alpha = 0.2f),
                                            selectedLabelColor = Cyan400
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // List of WiFi Cards
                            if (filteredEntries.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Wifi,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = if (searchQuery.isNotEmpty()) "No matching Wi-Fi networks" else "No networks in this category",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (searchQuery.isNotEmpty()) "Try a different search term or clear the filter." else "Tap '+ Add Wi-Fi' to store a new network password.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = filteredEntries,
                                        key = { it.id }
                                    ) { entry ->
                                        WifiCard(
                                            entry = entry,
                                            onCardClick = { viewModel.showDetail(entry) },
                                            onQrClick = { viewModel.showQr(entry) },
                                            onFavoriteToggle = { viewModel.toggleFavorite(entry) },
                                            onEdit = { viewModel.openEditEntry(entry) },
                                            onDelete = { viewModel.deleteEntry(entry) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Generator Tab
                        PasswordGeneratorSection(
                            onUsePasswordInNewNetwork = { generatedPass ->
                                viewModel.editingEntry.value = WifiEntry(
                                    ssid = "",
                                    password = generatedPass
                                )
                                viewModel.isAddEditSheetOpen.value = true
                            }
                        )
                    }

                    2 -> {
                        // Security Audit Tab
                        SecurityAuditSection(
                            entries = allEntries,
                            onSelectEntry = { entry ->
                                viewModel.showDetail(entry)
                            }
                        )
                    }

                    3 -> {
                        // Router Guide Tab
                        RouterGuideSection()
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet: Add/Edit Entry
    if (isAddEditOpen) {
        AddEditWifiSheet(
            existingEntry = editingEntry,
            onDismiss = { viewModel.closeAddEditSheet() },
            onSave = { entry -> viewModel.saveEntry(entry) }
        )
    }

    // Dialog: Full Detail & QR
    selectedDetailEntry?.let { entry ->
        WifiDetailDialog(
            entry = entry,
            onDismiss = { viewModel.closeDetail() },
            onEdit = {
                viewModel.openEditEntry(entry)
            },
            onDelete = {
                viewModel.deleteEntry(entry)
            },
            onFavoriteToggle = {
                viewModel.toggleFavorite(entry)
            }
        )
    }

    // Dialog: Fast QR Scan
    selectedQrEntry?.let { entry ->
        WifiQrDialog(
            entry = entry,
            onDismiss = { viewModel.closeQr() }
        )
    }

    // Dialog: Import / Export Backup
    importExportMode?.let { mode ->
        ImportExportDialog(
            mode = mode,
            exportJson = exportJsonText,
            onDismiss = { viewModel.closeImportExportDialog() },
            onImport = { json -> viewModel.importJson(json) }
        )
    }
}
