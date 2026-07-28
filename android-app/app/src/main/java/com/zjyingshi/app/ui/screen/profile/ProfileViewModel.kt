package com.zjyingshi.app.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    data class UserInfo(
        val userId: Long = 0L,
        val nickname: String = "追剧用户"
    )

    val userInfo: StateFlow<UserInfo> = combine(
        userPreferences.userId,
        userPreferences.nickname
    ) { uid, name ->
        UserInfo(userId = uid ?: 0L, nickname = name ?: "追剧用户")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserInfo())
}
