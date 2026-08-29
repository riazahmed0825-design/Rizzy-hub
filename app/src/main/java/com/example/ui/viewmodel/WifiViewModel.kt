package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.WifiEntry
import com.example.data.repository.WifiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ImportExportMode {
    EXPORT,
    IMPORT
}

class WifiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WifiRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = WifiRepository(db.wifiDao())
    }

    val allEntries: StateFlow<List<WifiEntry>> = repository.allEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val selectedSecurityFilter = MutableStateFlow("All")

    val filteredEntries: StateFlow<List<WifiEntry>> = combine(
        allEntries,
        searchQuery,
        selectedCategory,
        selectedSecurityFilter
    ) { entries, query, cat, sec ->
        entries.filter { entry ->
            val matchesQuery = query.isBlank() ||
                entry.ssid.contains(query, ignoreCase = true) ||
                entry.notes.contains(query, ignoreCase = true) ||
                entry.category.contains(query, ignoreCase = true)

            val matchesCategory = when (cat) {
                "All" -> true
                "Favorites" -> entry.isFavorite
                else -> entry.category.equals(cat, ignoreCase = true)
            }

            val matchesSecurity = when (sec) {
                "All" -> true
                else -> entry.securityType.contains(sec, ignoreCase = true)
            }

            matchesQuery && matchesCategory && matchesSecurity
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTab = MutableStateFlow(0) // 0: Vault, 1: Generator, 2: Audit, 3: Router Guide

    val selectedEntryForDetail = MutableStateFlow<WifiEntry?>(null)
    val selectedEntryForQr = MutableStateFlow<WifiEntry?>(null)
    val isAddEditSheetOpen = MutableStateFlow(false)
    val editingEntry = MutableStateFlow<WifiEntry?>(null)

    val importExportDialogState = MutableStateFlow<ImportExportMode?>(null)
    val exportJsonText = MutableStateFlow("")
    val snackbarMessage = MutableStateFlow<String?>(null)

    fun openAddEntry() {
        editingEntry.value = null
        isAddEditSheetOpen.value = true
    }

    fun openEditEntry(entry: WifiEntry) {
        editingEntry.value = entry
        isAddEditSheetOpen.value = true
    }

    fun closeAddEditSheet() {
        isAddEditSheetOpen.value = false
        editingEntry.value = null
    }

    fun showDetail(entry: WifiEntry) {
        selectedEntryForDetail.value = entry
    }

    fun closeDetail() {
        selectedEntryForDetail.value = null
    }

    fun showQr(entry: WifiEntry) {
        selectedEntryForQr.value = entry
    }

    fun closeQr() {
        selectedEntryForQr.value = null
    }

    fun toggleFavorite(entry: WifiEntry) {
        viewModelScope.launch {
            val updated = entry.copy(isFavorite = !entry.isFavorite, updatedAt = System.currentTimeMillis())
            repository.update(updated)
            if (selectedEntryForDetail.value?.id == entry.id) {
                selectedEntryForDetail.value = updated
            }
        }
    }

    fun saveEntry(entry: WifiEntry) {
        viewModelScope.launch {
            if (entry.id == 0L) {
                repository.insert(entry)
                showSnackbar("Network '${entry.ssid}' added to dictionary")
            } else {
                repository.update(entry.copy(updatedAt = System.currentTimeMillis()))
                showSnackbar("Network '${entry.ssid}' updated")
                if (selectedEntryForDetail.value?.id == entry.id) {
                    selectedEntryForDetail.value = entry
                }
            }
            closeAddEditSheet()
        }
    }

    fun deleteEntry(entry: WifiEntry) {
        viewModelScope.launch {
            repository.delete(entry)
            if (selectedEntryForDetail.value?.id == entry.id) {
                selectedEntryForDetail.value = null
            }
            showSnackbar("Removed '${entry.ssid}' from dictionary")
        }
    }

    fun openExportDialog() {
        val json = repository.exportToJson(allEntries.value)
        exportJsonText.value = json
        importExportDialogState.value = ImportExportMode.EXPORT
    }

    fun openImportDialog() {
        importExportDialogState.value = ImportExportMode.IMPORT
    }

    fun closeImportExportDialog() {
        importExportDialogState.value = null
    }

    fun importJson(jsonString: String) {
        viewModelScope.launch {
            try {
                val parsed = repository.parseFromJson(jsonString)
                if (parsed.isNotEmpty()) {
                    repository.insertAll(parsed)
                    closeImportExportDialog()
                    showSnackbar("Successfully imported ${parsed.size} Wi-Fi networks!")
                } else {
                    showSnackbar("No valid Wi-Fi entries found in JSON")
                }
            } catch (e: Exception) {
                showSnackbar("Import error: Invalid JSON structure")
            }
        }
    }

    fun showSnackbar(message: String) {
        snackbarMessage.value = message
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }
}
