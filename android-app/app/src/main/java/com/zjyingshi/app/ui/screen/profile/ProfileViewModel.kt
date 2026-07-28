package com.zjyingshi.app.ui.screen.profile

import androidx.lifecycle.ViewModel
import com.zjyingshi.app.data.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel()
