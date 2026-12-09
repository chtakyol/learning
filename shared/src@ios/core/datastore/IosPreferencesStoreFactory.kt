package com.cihatakyol.learning.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.cihatakyol.learning.core.platform.applicationDocumentsDirectory
import okio.Path.Companion.toPath

class IosPreferencesStoreFactory : PreferencesStoreFactory {
    private val filePath = applicationDocumentsDirectory() + "/learning.preferences_pb"

    override fun create(): DataStore<Preferences> =
        PreferenceDataStoreFactory.createWithPath(produceFile = { filePath.toPath() })
}
