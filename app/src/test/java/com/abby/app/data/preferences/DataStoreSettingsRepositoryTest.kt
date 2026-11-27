package com.abby.app.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.abby.app.domain.model.AppearanceSettings
import com.abby.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsRepositoryTest {

    @get:Rule val folder = TemporaryFolder()

    @Test fun `defaults, then saved values come back`() = runTest {
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { folder.newFile("test.preferences_pb") }
        val repo = DataStoreSettingsRepository(store)
        assertEquals(AppearanceSettings(), repo.appearance.first())

        repo.setTheme(ThemeMode.Dark)
        repo.setReduceMotion(true)
        assertEquals(AppearanceSettings(ThemeMode.Dark, reduceMotion = true), repo.appearance.first())
    }
}
