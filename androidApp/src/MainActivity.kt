package com.cihatakyol.learning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.cihatakyol.learning.core.network.AppConfig
import com.cihatakyol.learning.di.androidPlatformModule
import com.cihatakyol.learning.di.initKoin
import com.cihatakyol.learning.generated.BuildConfig
import org.koin.android.ext.koin.androidContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        initKoin(
            config = AppConfig(baseUrl = BuildConfig.ANDROID_BASE_URL),
            extra = {
                androidContext(applicationContext)
                modules(androidPlatformModule)
            },
        )

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
