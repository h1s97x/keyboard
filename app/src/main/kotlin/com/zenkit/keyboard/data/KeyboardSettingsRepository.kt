package com.zenkit.keyboard.data

import com.zenkit.keyboard.domain.KeyboardSettings
import com.zenkit.keyboard.domain.LayoutMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 设置仓库：内存 StateFlow + 本地 KeyValueStore 持久化，进程内共享单例由 AppContainer 持有。 */
class KeyboardSettingsRepository(
    private val store: KeyValueStore,
) {
    private val _settings = MutableStateFlow(KeyboardSettingsCodec.decode(store.getString(KeyboardSettingsCodec.KEY)))
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    @Synchronized
    fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        val current = _settings.value
        val updated = transform(current).normalized()
        if (updated == current) return
        _settings.value = updated
        store.putString(KeyboardSettingsCodec.KEY, KeyboardSettingsCodec.encode(updated))
    }

    fun updateLayout(layout: LayoutMode) {
        update { it.copy(layoutMode = layout) }
    }
}
