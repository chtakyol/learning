package com.cihatakyol.learning.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

/** Seam that supplies the platform-specific preferences file. */
interface PreferencesStoreFactory {
    fun create(): DataStore<Preferences>
}
