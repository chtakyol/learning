package com.cihatakyol.learning

import androidx.compose.ui.window.ComposeUIViewController
import com.cihatakyol.learning.core.network.AppConfig
import com.cihatakyol.learning.di.initKoin
import com.cihatakyol.learning.di.iosPlatformModule
import com.cihatakyol.learning.generated.BuildConfig
import platform.UIKit.UIViewController

fun ViewController(): UIViewController {
    initKoin(
        config = AppConfig(baseUrl = BuildConfig.IOS_BASE_URL),
        extra = {
            modules(iosPlatformModule)
        },
    )

    return ComposeUIViewController {
        App()
    }
}
