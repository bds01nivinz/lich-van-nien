package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.LichVanNienApp
import com.example.calendar.CalendarDayInfo
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.local.TaskEntity
import com.example.data.preferences.AppThemePreset
import com.example.data.preferences.BackgroundSource
import com.example.data.preferences.ThemeConfig
import com.example.ui.theme.ThemePresets
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as LichVanNienApp
    private val taskRepository = app.taskRepository
    private val themeRepository = app.themePreferencesRepository

    private val _currentDateTime = MutableStateFlow(ZonedDateTime.now(VietnameseLunarCalendar.VIETNAM_ZONE))
    val currentDateTime: StateFlow<ZonedDateTime> = _currentDateTime.asStateFlow()

    private val _selectedDate = MutableStateFlow(_currentDateTime.value.toLocalDate())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _displayedMonth = MutableStateFlow(YearMonth.from(_currentDateTime.value.toLocalDate()))
    val displayedMonth: StateFlow<YearMonth> = _displayedMonth.asStateFlow()

    val savedThemeConfig: StateFlow<ThemeConfig> = themeRepository.themeConfigFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemePresets.forPreset(AppThemePreset.IMPERIAL_LACQUER)
        )

    val lockscreenEnabled: StateFlow<Boolean> = themeRepository.lockscreenEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _draftThemeConfig = MutableStateFlow<ThemeConfig?>(null)
    val draftThemeConfig: StateFlow<ThemeConfig?> = _draftThemeConfig.asStateFlow()

    val activeDisplayTheme: StateFlow<ThemeConfig> = combine(
        savedThemeConfig,
        _draftThemeConfig
    ) { saved, draft ->
        draft ?: saved
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemePresets.forPreset(AppThemePreset.IMPERIAL_LACQUER)
    )

    val selectedDayInfo: StateFlow<CalendarDayInfo> = combine(
        _selectedDate,
        _currentDateTime
    ) { date, now ->
        VietnameseLunarCalendar.getDayInfo(date, now.hour)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VietnameseLunarCalendar.getDayInfo(
            _currentDateTime.value.toLocalDate(),
            _currentDateTime.value.hour
        )
    )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val weekTasks: StateFlow<List<TaskEntity>> = _selectedDate
        .flatMapLatest { date ->
            taskRepository.observeWeekTasks(date)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val pendingTasks: StateFlow<List<TaskEntity>> = taskRepository.observePendingTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val completedTasks: StateFlow<List<TaskEntity>> = taskRepository.observeCompletedHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTasks: StateFlow<List<TaskEntity>> = taskRepository.observeAllTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            taskRepository.removeLegacySampleTasksIfNeeded()
        }
        viewModelScope.launch {
            themeRepository.themeConfigFlow.collect { config ->
                com.example.data.preferences.ThemePreferencesRepository.writeThemeSnapshot(app, config)
            }
        }
        viewModelScope.launch {
            while (isActive) {
                _currentDateTime.value = ZonedDateTime.now(VietnameseLunarCalendar.VIETNAM_ZONE)
                delay(1000L)
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _displayedMonth.value = YearMonth.from(date)
    }

    fun jumpToToday() {
        val today = ZonedDateTime.now(VietnameseLunarCalendar.VIETNAM_ZONE).toLocalDate()
        _selectedDate.value = today
        _displayedMonth.value = YearMonth.from(today)
    }

    fun changeMonth(deltaMonths: Long) {
        _displayedMonth.value = _displayedMonth.value.plusMonths(deltaMonths)
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.saveTask(task)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.deleteTask(taskId)
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompleted(task)
        }
    }

    fun setLockscreenEnabled(enabled: Boolean) {
        viewModelScope.launch {
            themeRepository.setLockscreenEnabled(enabled)
        }
    }

    fun setShowPinnedCard(enabled: Boolean) {
        viewModelScope.launch {
            val base = _draftThemeConfig.value ?: savedThemeConfig.value
            val updated = base.copy(showPinnedCard = enabled)
            com.example.data.preferences.ThemePreferencesRepository.writeThemeSnapshot(app, updated)
            themeRepository.saveThemeConfig(updated)
            if (_draftThemeConfig.value != null) {
                _draftThemeConfig.value = updated
            }
            if (com.example.data.preferences.ThemePreferencesRepository.isLockscreenFlagActive(app)) {
                com.example.lockscreen.LockScreenService.refreshCard(app)
            }
        }
    }

    // Theme preview & persistence controls
    fun beginThemeEditing() {
        if (_draftThemeConfig.value == null) {
            _draftThemeConfig.value = savedThemeConfig.value
        }
    }

    fun updateDraftTheme(transform: (ThemeConfig) -> ThemeConfig) {
        val base = _draftThemeConfig.value ?: savedThemeConfig.value
        _draftThemeConfig.value = transform(base)
    }

    fun selectDraftPreset(preset: AppThemePreset) {
        val current = _draftThemeConfig.value ?: savedThemeConfig.value
        val presetConfig = ThemePresets.forPreset(preset)
        _draftThemeConfig.value = presetConfig.copy(
            customImagePath = current.customImagePath,
            customFontPath = current.customFontPath,
            customFontName = current.customFontName,
            showPinnedCard = current.showPinnedCard,
            showOwnerInfo = current.showOwnerInfo,
            ownerDisplayName = current.ownerDisplayName,
            ownerSubtitle = current.ownerSubtitle,
            showLockscreenQr = current.showLockscreenQr,
            qrSourceMode = current.qrSourceMode,
            qrBankBin = current.qrBankBin,
            qrBankAccount = current.qrBankAccount,
            qrAccountOwner = current.qrAccountOwner,
            customQrImagePath = current.customQrImagePath
        )
    }

    fun importGalleryWallpaper(uri: Uri) {
        viewModelScope.launch {
            val savedPath = themeRepository.copyGalleryWallpaperToInternal(uri) ?: return@launch
            updateDraftTheme { current ->
                current.copy(
                    backgroundSource = BackgroundSource.CUSTOM_GALLERY,
                    customImagePath = savedPath
                )
            }
        }
    }

    fun importQrImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = themeRepository.copyQrImageToInternal(uri) ?: return@launch
            updateDraftTheme { current ->
                current.copy(
                    showLockscreenQr = true,
                    qrSourceMode = com.example.data.preferences.QrSourceMode.UPLOADED_IMAGE,
                    customQrImagePath = savedPath
                )
            }
        }
    }

    fun importCustomFont(uri: Uri, onResult: (Boolean, String?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val imported = themeRepository.importCustomFontFile(uri)
            if (imported != null) {
                val (path, name) = imported
                updateDraftTheme { current ->
                    current.copy(
                        customFontPath = path,
                        customFontName = name
                    )
                }
                onResult(true, name)
            } else {
                onResult(false, null)
            }
        }
    }

    fun applyDraftTheme() {
        val draft = _draftThemeConfig.value ?: return
        viewModelScope.launch {
            com.example.data.preferences.ThemePreferencesRepository.writeThemeSnapshot(app, draft)
            themeRepository.saveThemeConfig(draft)
            _draftThemeConfig.value = null
            if (com.example.data.preferences.ThemePreferencesRepository.isLockscreenFlagActive(app)) {
                com.example.lockscreen.LockScreenService.refreshCard(app)
            }
        }
    }

    fun discardDraftTheme() {
        _draftThemeConfig.value = null
    }
}
