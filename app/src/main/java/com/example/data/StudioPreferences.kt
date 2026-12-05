package com.example.data

import android.app.ActivityManager
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ExportResolution
import com.example.model.LogoConfig
import com.example.model.LogoPosition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "newscut_prefs")

data class StudioSettings(
    val defaultLogoEnabled: Boolean = true,
    val defaultLogoUri: String? = null,
    val defaultLogoPosition: LogoPosition = LogoPosition.TOP_RIGHT,
    val defaultLogoSize: Float = 0.13f,
    val defaultLogoOpacity: Float = 0.92f,
    val defaultResolution: ExportResolution = ExportResolution.HD_720P,
    val lowRamMode: Boolean = false
) {
    fun toLogoConfig(): LogoConfig = LogoConfig(
        enabled = defaultLogoEnabled,
        customUri = defaultLogoUri,
        position = defaultLogoPosition,
        sizePercent = defaultLogoSize,
        opacity = defaultLogoOpacity,
        animatedPulse = true
    )
}

class StudioPreferences(private val context: Context) {

    private object Keys {
        val LOGO_ENABLED = booleanPreferencesKey("default_logo_enabled")
        val LOGO_URI = stringPreferencesKey("default_logo_uri")
        val LOGO_POSITION = stringPreferencesKey("default_logo_position")
        val LOGO_SIZE = floatPreferencesKey("default_logo_size")
        val LOGO_OPACITY = floatPreferencesKey("default_logo_opacity")
        val EXPORT_RES = stringPreferencesKey("default_export_res")
    }

    private val isDeviceLowRam: Boolean by lazy {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        am?.isLowRamDevice == true || totalMb in 1..2300
    }

    val settings: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val defaultRes = if (isDeviceLowRam) ExportResolution.FAST_480P else ExportResolution.HD_720P
        val resName = prefs[Keys.EXPORT_RES]
        val posName = prefs[Keys.LOGO_POSITION]

        StudioSettings(
            defaultLogoEnabled = prefs[Keys.LOGO_ENABLED] ?: true,
            defaultLogoUri = prefs[Keys.LOGO_URI]?.ifBlank { null },
            defaultLogoPosition = posName?.let { runCatching { LogoPosition.valueOf(it) }.getOrNull() }
                ?: LogoPosition.TOP_RIGHT,
            defaultLogoSize = prefs[Keys.LOGO_SIZE] ?: 0.13f,
            defaultLogoOpacity = prefs[Keys.LOGO_OPACITY] ?: 0.92f,
            defaultResolution = resName?.let { runCatching { ExportResolution.valueOf(it) }.getOrNull() }
                ?: defaultRes,
            lowRamMode = isDeviceLowRam
        )
    }

    suspend fun saveDefaultLogo(config: LogoConfig) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.LOGO_ENABLED] = config.enabled
            prefs[Keys.LOGO_URI] = config.customUri ?: ""
            prefs[Keys.LOGO_POSITION] = config.position.name
            prefs[Keys.LOGO_SIZE] = config.sizePercent
            prefs[Keys.LOGO_OPACITY] = config.opacity
        }
    }

    suspend fun saveDefaultResolution(resolution: ExportResolution) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.EXPORT_RES] = resolution.name
        }
    }
}
