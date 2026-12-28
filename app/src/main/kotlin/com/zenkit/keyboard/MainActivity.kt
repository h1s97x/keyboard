package com.zenkit.keyboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.zenkit.keyboard.ui.KeyboardApp

class MainActivity : ComponentActivity() {
    private var showSettings by mutableStateOf(false)
    private var refreshKey by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        showSettings = savedInstanceState?.getBoolean(KEY_SHOW_SETTINGS, false)
            ?: intent.getBooleanExtra(EXTRA_OPEN_SETTINGS, false)
        val container = (application as KeyboardApplication).container
        setContent {
            BackHandler(enabled = showSettings) { showSettings = false }
            KeyboardApp(
                container = container,
                showSettings = showSettings,
                onShowSettingsChange = { showSettings = it },
                refreshKey = refreshKey,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // 键盘上的齿轮入口通过 EXTRA_OPEN_SETTINGS 直接打开设置页
        if (intent.getBooleanExtra(EXTRA_OPEN_SETTINGS, false)) {
            showSettings = true
            intent.removeExtra(EXTRA_OPEN_SETTINGS)
        }
    }

    override fun onResume() {
        super.onResume()
        // 每次回到前台刷新「已启用 / 默认输入法」状态
        refreshKey++
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SHOW_SETTINGS, showSettings)
    }

    companion object {
        const val EXTRA_OPEN_SETTINGS = "extra_open_settings"
        private const val KEY_SHOW_SETTINGS = "key_show_settings"
    }
}
