package com.yunx.cloud.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.yunx.cloud.data.prefs.SettingsRepository

/**
 * 主题控制器（单例）：
 * - 内存中持有主题设置（mutableStateOf），修改后 Compose 自动重组、主题即时生效；
 * - 首次启动默认采用「深邃黑曜石暗调 + 冰川青微光」旗舰视觉，同时完整保留用户切换浅色/跟随系统/动态取色/自定义种子色能力。
 */
object ThemeController {

    /** 深色模式：0=跟随系统，1=浅色，2=深色（首次默认 2=黑曜石深色） */
    var darkMode by mutableStateOf(2)
        private set

    /** 主题色模式：0=动态色彩，1=默认黑曜石冰川青，2=自定义种子色（首次默认 1） */
    var colorMode by mutableStateOf(1)
        private set

    /** 自定义主题种子色（ARGB） */
    var seedColor by mutableStateOf(0xFF38BDF8L)
        private set

    private var initialized = false

    /** 从持久化存储加载（幂等；首次调用有效） */
    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext
            .getSharedPreferences("yunx_settings", Context.MODE_PRIVATE)
        val s = SettingsRepository(context)
        darkMode = if (prefs.contains("dark_mode")) s.darkMode else 2
        colorMode = if (prefs.contains("theme_color_mode")) s.themeColorMode else 1
        seedColor = if (prefs.contains("theme_seed_color")) s.themeSeedColor else 0xFF38BDF8L
        initialized = true
    }

    /** 设置深色模式并持久化 */
    fun setDarkMode(context: Context, value: Int) {
        darkMode = value.coerceIn(0, 2)
        SettingsRepository(context).darkMode = darkMode
    }

    /** 设置主题色模式并持久化（0=动态 / 1=默认 / 2=自定义） */
    fun setColorMode(context: Context, value: Int) {
        colorMode = value.coerceIn(0, 2)
        SettingsRepository(context).themeColorMode = colorMode
    }

    /** 设置自定义种子色（自动切到自定义模式）并持久化 */
    fun setSeedColor(context: Context, argb: Long) {
        seedColor = argb
        colorMode = 2
        SettingsRepository(context).apply {
            themeSeedColor = argb
            themeColorMode = 2
        }
    }
}
