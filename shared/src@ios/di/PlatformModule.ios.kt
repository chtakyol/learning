package com.cihatakyol.learning.di

import com.cihatakyol.learning.core.database.DatabaseFactory
import com.cihatakyol.learning.core.database.IosDatabaseFactory
import com.cihatakyol.learning.core.datastore.IosPreferencesStoreFactory
import com.cihatakyol.learning.core.datastore.PreferencesStoreFactory
import org.koin.dsl.module

val iosPlatformModule = module {
    single<DatabaseFactory> { IosDatabaseFactory() }
    single<PreferencesStoreFactory> { IosPreferencesStoreFactory() }
}
