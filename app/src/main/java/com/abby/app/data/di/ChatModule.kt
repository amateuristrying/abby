package com.abby.app.data.di

import android.content.Context
import com.abby.app.BuildConfig
import com.abby.app.R
import com.abby.app.data.chat.PreviewChatEngine
import com.abby.app.data.chat.PreviewCopy
import com.abby.app.domain.chat.ChatEngine
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.SessionMode
import com.abby.app.domain.repository.ConversationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Work that should outlive any one screen. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object ChatModule {

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** The only engine until Phase 3 adds the model router. */
    @Provides
    @Singleton
    fun provideChatEngine(@ApplicationContext context: Context): ChatEngine = PreviewChatEngine(
        copy = PreviewCopy(
            lead = context.getString(R.string.preview_lead),
            byMode = mapOf(
                SessionMode.Chat to context.getString(R.string.preview_chat),
                SessionMode.Brainstorm to context.getString(R.string.preview_brainstorm),
                SessionMode.Write to context.getString(R.string.preview_write),
                SessionMode.List to context.getString(R.string.preview_list),
                SessionMode.Plan to context.getString(R.string.preview_plan),
            ),
            photos = context.getString(R.string.preview_photos),
            photosOnlyQuote = context.getString(R.string.preview_photos_only),
        ),
        allowFailTag = BuildConfig.DEBUG,
    )

    @Provides
    @Singleton
    fun provideReplyCoordinator(
        conversations: ConversationRepository,
        engine: ChatEngine,
        @ApplicationScope scope: CoroutineScope,
    ): ReplyCoordinator = ReplyCoordinator(conversations, engine, scope)
}
