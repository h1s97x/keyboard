package com.zenkit.keyboard

import android.app.Application

class KeyboardApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
