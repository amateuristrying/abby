package com.abby.app

import android.app.Application
import android.content.Intent
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AbbyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        releaseStalePhotoGrants()
    }

    /**
     * The composer keeps read access to picked photos so they survive the
     * activity closing. Conversations live in memory for now
     * (InMemoryConversationRepository), so on a fresh process nothing refers
     * to those photos any more: give the access back.
     * Remove this when conversations are persisted (Phase 4).
     */
    private fun releaseStalePhotoGrants() {
        contentResolver.persistedUriPermissions.forEach {
            runCatching { contentResolver.releasePersistableUriPermission(it.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
    }
}
