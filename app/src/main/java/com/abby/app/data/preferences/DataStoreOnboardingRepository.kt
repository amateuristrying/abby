package com.abby.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.abby.app.domain.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreOnboardingRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : OnboardingRepository {

    override val isComplete: Flow<Boolean> = dataStore.data.map { it[KEY] ?: false }

    override suspend fun setComplete(complete: Boolean) {
        dataStore.edit { it[KEY] = complete }
    }

    private companion object {
        val KEY = booleanPreferencesKey("onboarding_complete")
    }
}
