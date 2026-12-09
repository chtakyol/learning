package com.cihatakyol.learning.di

import com.cihatakyol.learning.core.database.AndroidDatabaseFactory
import com.cihatakyol.learning.core.database.DatabaseFactory
import com.cihatakyol.learning.core.datastore.AndroidPreferencesStoreFactory
import com.cihatakyol.learning.core.datastore.PreferencesStoreFactory
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidPlatformModule = module {
    single<DatabaseFactory> { AndroidDatabaseFactory(androidContext()) }
    single<PreferencesStoreFactory> { AndroidPreferencesStoreFactory(androidContext()) }
}
