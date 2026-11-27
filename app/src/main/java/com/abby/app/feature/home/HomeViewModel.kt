package com.abby.app.feature.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.SessionMode
import com.abby.app.domain.repository.ConversationRepository
import com.abby.app.feature.composer.MaxAttachments
import com.abby.app.feature.composer.insertDictation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    /** Mode picked with `+`; null means a plain chat. */
    val mode: SessionMode? = null,
    val attachments: List<String> = emptyList(),
    /** Set when a conversation should open; cleared by [HomeViewModel.onConversationOpened]. */
    val openConversation: String? = null,
    /** Set when picked photos went over the limit; cleared by [HomeViewModel.onNoticeShown]. */
    val photoLimitReached: Boolean = false,
)

@OptIn(SavedStateHandleSaveableApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val conversations: ConversationRepository,
    private val replies: ReplyCoordinator,
    private val saved: SavedStateHandle,
) : ViewModel() {

    /** The one canonical draft. Survives rotation and process death. */
    val draft: TextFieldState by saved.saveable(saver = TextFieldState.Saver) { TextFieldState() }

    private val transient = MutableStateFlow(Transient())
    private data class Transient(val open: String? = null, val limit: Boolean = false)

    val state: StateFlow<HomeUiState> = combine(
        saved.getStateFlow<String?>(KEY_MODE, null).map { name -> name?.let(SessionMode::valueOf) },
        saved.getStateFlow(KEY_ATTACHMENTS, emptyList<String>()),
        transient,
    ) { mode, attachments, t -> HomeUiState(mode, attachments, t.open, t.limit) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private var mode: SessionMode?
        get() = saved.get<String>(KEY_MODE)?.let(SessionMode::valueOf)
        set(value) { saved[KEY_MODE] = value?.name }

    private var attachments: List<String>
        get() = saved.get<List<String>>(KEY_ATTACHMENTS).orEmpty()
        set(value) { saved[KEY_ATTACHMENTS] = ArrayList(value) }

    fun selectMode(selected: SessionMode?) {
        mode = selected?.takeUnless { it == SessionMode.Chat }
    }

    fun addAttachments(uris: List<String>) {
        val merged = (attachments + uris).distinct()
        attachments = merged.take(MaxAttachments)
        if (merged.size > MaxAttachments) transient.update { it.copy(limit = true) }
    }

    fun removeAttachment(uri: String) {
        attachments = attachments - uri
    }

    fun insertDictation(text: String) = draft.insertDictation(text)

    /** Starts a conversation with the draft. Does nothing if there's nothing to send. */
    fun send() {
        val text = draft.text.toString().trim()
        val photos = attachments
        if (text.isEmpty() && photos.isEmpty() || opening) return
        val sessionMode = mode ?: SessionMode.Chat
        draft.clearText()
        attachments = emptyList()
        mode = null
        open { conversations.create(sessionMode, text, photos).also(replies::reply) }
    }

    /** A quick-action card: opens an empty conversation in that mode. */
    fun startConversation(selected: SessionMode) = open { conversations.create(selected) }

    fun onConversationOpened() = transient.update { it.copy(open = null) }

    fun onNoticeShown() = transient.update { it.copy(limit = false) }

    /** Ignores repeat taps while a conversation is being opened. */
    private fun open(create: suspend () -> String) {
        if (transient.value.open != null || opening) return
        opening = true
        viewModelScope.launch {
            try {
                val id = create()
                transient.update { it.copy(open = id) }
            } finally {
                opening = false
            }
        }
    }

    private var opening = false

    private companion object {
        const val KEY_MODE = "mode"
        const val KEY_ATTACHMENTS = "attachments"
    }
}
