package com.kudoz.app

import android.app.Application
import com.kudoz.app.data.cloud.CloudSyncManager
import com.kudoz.app.data.local.AppPreferences
import com.kudoz.app.data.local.KudozDatabase
import com.kudoz.app.data.local.PinPreferences
import com.kudoz.app.data.repository.KudozRepository

class KudozApplication : Application() {
    val database by lazy { KudozDatabase.getInstance(this) }
    val repository by lazy { KudozRepository(database.kudozDao()) }
    val pinPreferences by lazy { PinPreferences(this) }
    val appPreferences by lazy { AppPreferences(this) }
    val cloudSyncManager by lazy { CloudSyncManager() }
}
