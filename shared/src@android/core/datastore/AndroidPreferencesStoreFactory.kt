package com.cihatakyol.learning.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File
import okio.Path.Companion.toPath

class AndroidPreferencesStoreFactory(context: Context) : PreferencesStoreFactory {
    private val filePath = File(context.applicationContext.filesDir, PREFERENCES_FILE).absolutePath

    override fun create(): DataStore<Preferences> =
        PreferenceDataStoreFactory.createWithPath(produceFile = { filePath.toPath() })

    private companion object {
        const val PREFERENCES_FILE = "learning.preferences_pb"
    }
}
