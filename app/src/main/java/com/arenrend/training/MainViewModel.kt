package com.arenrend.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.model.ThemeMode
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.repository.WorkoutSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val activeSessionId: Long? = null,
    val activeSessionName: String? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    sessionRepository: WorkoutSessionRepository
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.observeSettings(),
        sessionRepository.observeActiveSession()
    ) { settings, activeSession ->
        MainUiState(
            themeMode = settings.themeMode,
            activeSessionId = activeSession?.id,
            activeSessionName = activeSession?.name
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )
}
