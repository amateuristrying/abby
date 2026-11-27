package com.abby.app.feature.conversations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abby.app.domain.model.Conversation
import com.abby.app.domain.repository.ConversationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ConversationsViewModel @Inject constructor(repository: ConversationRepository) : ViewModel() {
    /** Null while loading, so the empty state doesn't flash. */
    val conversations: StateFlow<List<Conversation>?> = repository.conversations
        .map<List<Conversation>, List<Conversation>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
