package com.abby.app.feature.conversation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.Conversation
import com.abby.app.domain.repository.ConversationRepository
import com.abby.app.feature.composer.MaxAttachments
import com.abby.app.feature.composer.insertDictation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ConversationUiState {
    data object Loading : ConversationUiState
    /** The id isn't known: conversations aren't persisted yet, so process death loses them. */
    data object Missing : ConversationUiState
    data class Ready(
        val conversation: Conversation,
        val attachments: List<String>,
        val photoLimitReached: Boolean,
    ) : ConversationUiState {
        val replying: Boolean get() = conversation.isReplying
        /** Only the latest Abby reply offers Retry once finished. */
        val lastAbbyMessageId: String? get() = conversation.messages.lastOrNull()?.takeIf { it.author == Author.Abby }?.id
    }
}

@OptIn(SavedStateHandleSaveableApi::class)
@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val conversations: ConversationRepository,
    private val replies: ReplyCoordinator,
    private val saved: SavedStateHandle,
) : ViewModel() {

    /** Route argument from [com.abby.app.navigation.ConversationRoute]. */
    private val id: String = checkNotNull(saved["id"]) { "ConversationRoute needs an id" }

    val draft: TextFieldState by saved.saveable(saver = TextFieldState.Saver) { TextFieldState() }

    private val limit = MutableStateFlow(false)

    val state: StateFlow<ConversationUiState> = combine(
        conversations.observe(id),
        saved.getStateFlow(KEY_ATTACHMENTS, emptyList<String>()),
        limit,
    ) { conversation, attachments, overLimit ->
        if (conversation == null) ConversationUiState.Missing
        else ConversationUiState.Ready(conversation, attachments, overLimit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ConversationUiState.Loading)

    private var attachments: List<String>
        get() = saved.get<List<String>>(KEY_ATTACHMENTS).orEmpty()
        set(value) { saved[KEY_ATTACHMENTS] = ArrayList(value) }

    fun addAttachments(uris: List<String>) {
        val merged = (attachments + uris).distinct()
        attachments = merged.take(MaxAttachments)
        if (merged.size > MaxAttachments) limit.value = true
    }

    fun removeAttachment(uri: String) {
        attachments = attachments - uri
    }

    fun insertDictation(text: String) = draft.insertDictation(text)

    fun onNoticeShown() {
        limit.value = false
    }

    /** Sends the draft and asks Abby to reply. Ignored while a reply is still streaming. */
    fun send() {
        val text = draft.text.toString().trim()
        val photos = attachments
        val ready = state.value as? ConversationUiState.Ready
        if (text.isEmpty() && photos.isEmpty() || ready?.replying == true) return
        draft.clearText()
        attachments = emptyList()
        viewModelScope.launch {
            conversations.addUserMessage(id, text, photos)
            replies.reply(id)
        }
    }

    fun stop() = replies.stop(id)

    fun retry(messageId: String) = replies.retry(id, messageId)

    private companion object {
        const val KEY_ATTACHMENTS = "attachments"
    }
}
