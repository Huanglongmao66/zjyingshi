package com.zjyingshi.app.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {
    data class SettingsUiState(
        val playSpeed: String = "1.0",
        val defaultQuality: String = "sd",
        val autoPlay: Boolean = true,
        val muteDefault: Boolean = false
    )
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                userPreferences.playSpeed,
                userPreferences.defaultQuality,
                userPreferences.autoPlay,
                userPreferences.muteDefault
            ) { speed, quality, auto, mute ->
                SettingsUiState(speed, quality, auto, mute)
            }.collect { _uiState.value = it }
        }
    }

    fun setPlaySpeed(speed: String) = viewModelScope.launch { userPreferences.setPlaySpeed(speed) }
    fun setDefaultQuality(q: String) = viewModelScope.launch { userPreferences.setDefaultQuality(q) }
    fun setAutoPlay(v: Boolean) = viewModelScope.launch { userPreferences.setAutoPlay(v) }
    fun setMuteDefault(v: Boolean) = viewModelScope.launch { userPreferences.setMuteDefault(v) }
}
