package com.abby.app.feature.conversations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.Conversation
import com.abby.app.domain.repository.ConversationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationsViewModel @Inject constructor(
    private val repository: ConversationRepository,
    private val replies: ReplyCoordinator,
) : ViewModel() {
    /** Null while loading, so the empty state doesn't flash. */
    val conversations: StateFlow<List<Conversation>?> = repository.conversations
        .map<List<Conversation>, List<Conversation>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Call only after the user confirmed. Stops its reply first so nothing writes into it. */
    fun delete(id: String) {
        replies.stop(id)
        viewModelScope.launch { repository.delete(id) }
    }
}
