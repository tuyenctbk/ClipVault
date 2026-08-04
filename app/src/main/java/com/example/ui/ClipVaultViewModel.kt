package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ClipItem
import com.example.data.ClipRepository
import com.example.util.ClipCategory
import com.example.util.ClipClassifier
import com.example.util.ClipboardHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ClipVaultViewModel(private val repository: ClipRepository) : ViewModel() {

    private val prefs = repository.getSharedPreferences()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ClipCategory.ALL)
    val selectedCategory: StateFlow<ClipCategory> = _selectedCategory.asStateFlow()

    private val _incognitoMode = MutableStateFlow(prefs.getBoolean("incognito_mode", false))
    val incognitoMode: StateFlow<Boolean> = _incognitoMode.asStateFlow()

    private val _autoCaptureEnabled = MutableStateFlow(prefs.getBoolean("auto_capture_enabled", true))
    val autoCaptureEnabled: StateFlow<Boolean> = _autoCaptureEnabled.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _currentSystemClipboard = MutableStateFlow<String?>(null)
    val currentSystemClipboard: StateFlow<String?> = _currentSystemClipboard.asStateFlow()

    private val _shareNotification = MutableStateFlow<String?>(null)
    val shareNotification: StateFlow<String?> = _shareNotification.asStateFlow()

    fun showShareNotification(message: String) {
        _shareNotification.value = message
    }

    fun clearShareNotification() {
        _shareNotification.value = null
    }

    val totalCount: StateFlow<Int> = repository.clipCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val pinnedCount: StateFlow<Int> = repository.pinnedCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val clips: StateFlow<List<ClipItem>> = combine(_searchQuery, _selectedCategory) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        if (query.isNotBlank()) {
            when (category) {
                ClipCategory.ALL -> repository.searchClips(query)
                ClipCategory.PINNED -> repository.searchPinnedClips(query)
                else -> repository.searchClipsWithCategory(query, category.name)
            }
        } else {
            repository.getClipsByCategory(category)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.initializeStarterDataIfEmpty()
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: ClipCategory) {
        _selectedCategory.value = category
    }

    fun toggleIncognitoMode() {
        val newValue = !_incognitoMode.value
        _incognitoMode.value = newValue
        prefs.edit().putBoolean("incognito_mode", newValue).apply()
        repository.syncService()
    }

    fun toggleAutoCapture() {
        val newValue = !_autoCaptureEnabled.value
        _autoCaptureEnabled.value = newValue
        prefs.edit().putBoolean("auto_capture_enabled", newValue).apply()
        repository.syncService()
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode).apply()
    }

    private var _lastAutoSyncedText: String? = null

    fun checkClipboard(context: Context) {
        val systemText = ClipboardHelper.getPrimaryClipText(context)
        _currentSystemClipboard.value = systemText

        if (systemText != null && _autoCaptureEnabled.value && !_incognitoMode.value) {
            // Only auto-save when the content has actually changed since last sync
            if (systemText != _lastAutoSyncedText) {
                _lastAutoSyncedText = systemText
                viewModelScope.launch {
                    repository.saveCapturedText(systemText, sourceApp = "Auto Sync")
                }
            }
        }
    }

    fun saveCurrentClipboardToVault() {
        val text = _currentSystemClipboard.value ?: return
        viewModelScope.launch {
            repository.saveCapturedText(text, sourceApp = "Manual Capture")
        }
    }

    fun addCustomSnippet(
        content: String,
        label: String,
        category: String,
        isPinned: Boolean,
        isSensitive: Boolean
    ) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val classifiedCategory = if (category.isBlank()) ClipClassifier.classify(content).name else category
            val newClip = ClipItem(
                content = content.trim(),
                category = classifiedCategory,
                isPinned = isPinned,
                isSensitive = isSensitive,
                timestamp = System.currentTimeMillis(),
                copyCount = 1,
                label = label.trim(),
                sourceApp = "Manual Input"
            )
            repository.insertClip(newClip)
        }
    }

    fun togglePin(clip: ClipItem) {
        viewModelScope.launch {
            repository.togglePin(clip)
        }
    }

    fun updateClip(clip: ClipItem) {
        viewModelScope.launch {
            repository.updateClip(clip)
        }
    }

    fun deleteClip(clip: ClipItem) {
        viewModelScope.launch {
            repository.deleteClip(clip)
        }
    }

    fun copyClipToClipboard(clip: ClipItem) {
        viewModelScope.launch {
            repository.recordCopyAction(clip)
        }
    }

    fun clearUnpinned() {
        viewModelScope.launch {
            repository.clearUnpinnedClips()
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAllClips()
        }
    }

    fun exportVaultJson(): String {
        return repository.exportVaultToJson(clips.value)
    }

    suspend fun importBackup(jsonStr: String): Result<Int> {
        return try {
            val count = repository.importClipsFromJson(jsonStr)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class ClipVaultViewModelFactory(private val repository: ClipRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClipVaultViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClipVaultViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
