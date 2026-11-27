package com.abby.app.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.abby.app.data.conversation.InMemoryConversationRepository
import com.abby.app.data.preferences.DataStoreOnboardingRepository
import com.abby.app.data.preferences.DataStoreSettingsRepository
import com.abby.app.domain.repository.ConversationRepository
import com.abby.app.domain.repository.OnboardingRepository
import com.abby.app.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindOnboardingRepository(impl: DataStoreOnboardingRepository): OnboardingRepository

    @Binds
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindConversationRepository(impl: InMemoryConversationRepository): ConversationRepository

    companion object {
        @Provides
        @Singleton
        fun providePreferences(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("abby_preferences") }
    }
}
