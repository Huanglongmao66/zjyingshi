package com.zjyingshi.app.data.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户偏好存储（DataStore）
 */
@Singleton
class UserPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object { private const val TAG = "UserPreferences" }

    // Key 定义
    private val KEY_DEVICE_ID = stringPreferencesKey("device_id")
    private val KEY_USER_ID = longPreferencesKey("user_id")
    private val KEY_NICKNAME = stringPreferencesKey("nickname")
    private val KEY_PLAY_SPEED = stringPreferencesKey("play_speed")
    private val KEY_DEFAULT_QUALITY = stringPreferencesKey("default_quality")
    private val KEY_AUTO_PLAY = booleanPreferencesKey("auto_play")
    private val KEY_MUTE_DEFAULT = booleanPreferencesKey("mute_default")

    /** 设备标识 */
    val deviceId: Flow<String?> = dataStore.data.map { it[KEY_DEVICE_ID] }
    suspend fun setDeviceId(id: String) = dataStore.edit { it[KEY_DEVICE_ID] = id }

    /** 用户ID */
    val userId: Flow<Long?> = dataStore.data.map { it[KEY_USER_ID] }
    suspend fun setUserId(id: Long) = dataStore.edit { it[KEY_USER_ID] = id }

    suspend fun getDeviceId(): String? = dataStore.data.map { it[KEY_DEVICE_ID] }.let { flow ->
        var result: String? = null
        flow.collect { result = it; return@collect }
        result
    }

    /** 昵称 */
    val nickname: Flow<String?> = dataStore.data.map { it[KEY_NICKNAME] }
    suspend fun setNickname(name: String) = dataStore.edit { it[KEY_NICKNAME] = name }

    /** 默认倍速 */
    val playSpeed: Flow<String> = dataStore.data.map { it[KEY_PLAY_SPEED] ?: "1.0" }
    suspend fun setPlaySpeed(speed: String) = dataStore.edit { it[KEY_PLAY_SPEED] = speed }

    /** 默认画质 */
    val defaultQuality: Flow<String> = dataStore.data.map { it[KEY_DEFAULT_QUALITY] ?: "sd" }
    suspend fun setDefaultQuality(q: String) = dataStore.edit { it[KEY_DEFAULT_QUALITY] = q }

    /** 自动播放 */
    val autoPlay: Flow<Boolean> = dataStore.data.map { it[KEY_AUTO_PLAY] ?: true }
    suspend fun setAutoPlay(v: Boolean) = dataStore.edit { it[KEY_AUTO_PLAY] = v }

    /** 默认静音 */
    val muteDefault: Flow<Boolean> = dataStore.data.map { it[KEY_MUTE_DEFAULT] ?: false }
    suspend fun setMuteDefault(v: Boolean) = dataStore.edit { it[KEY_MUTE_DEFAULT] = v }
}
