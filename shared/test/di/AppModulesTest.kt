package com.cihatakyol.learning.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.cihatakyol.learning.core.database.AppDatabase
import com.cihatakyol.learning.core.database.DatabaseFactory
import com.cihatakyol.learning.core.datastore.FakeDataStore
import com.cihatakyol.learning.core.datastore.PreferencesRepository
import com.cihatakyol.learning.core.datastore.PreferencesStoreFactory
import com.cihatakyol.learning.core.dispatchers.DispatcherProvider
import com.cihatakyol.learning.core.network.AppConfig
import io.ktor.client.HttpClient
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class AppModulesTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun resolvesSharedGraphWithPlatformSeams() {
        val koin = koinApplication {
            modules(
                appModules(AppConfig(debugLogging = false)) + module {
                    single<DatabaseFactory> {
                        object : DatabaseFactory {
                            override fun create(): AppDatabase = error("database is not resolved in this test")
                        }
                    }
                    single<PreferencesStoreFactory> {
                        object : PreferencesStoreFactory {
                            override fun create(): DataStore<Preferences> = FakeDataStore()
                        }
                    }
                },
            )
        }.koin

        try {
            assertNotNull(koin.get<DispatcherProvider>())
            assertNotNull(koin.get<HttpClient>())
            assertNotNull(koin.get<PreferencesRepository>())
            assertEquals("https://example.invalid/", koin.get<AppConfig>().baseUrl)
        } finally {
            koin.close()
        }
    }

    @Test
    fun secondInitKoinCallIsNoOp() {
        stopKoin()

        initKoin(AppConfig(debugLogging = false))
        initKoin(AppConfig(debugLogging = false))

        assertNotNull(GlobalContext.getOrNull())
    }
}
