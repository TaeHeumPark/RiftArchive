package com.taeheum.riftarchive

import android.app.Application

class RiftArchiveApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

