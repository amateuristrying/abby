package com.abby.app.domain.chat

import com.abby.app.domain.model.Message
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.flow.Flow

/** What an engine is asked: the session's mode and everything said so far. */
data class ChatRequest(
    val mode: SessionMode,
    /** Oldest first; ends with the user message being answered. */
    val history: List<Message>,
)

/**
 * Produces Abby's reply as a stream of text pieces. Provider-independent: the
 * preview engine implements it now; the AI model router (Phase 3) will too.
 *
 * An engine only produces text. It never acts on the phone or the user's
 * accounts — actions go through the agent layer with confirmation (Phase 5).
 *
 * The flow completes when the reply is finished and throws if it fails.
 * Cancelling collection stops generation.
 */
interface ChatEngine {
    /** True for engines that don't use a real model. Their replies are labelled. */
    val isPreview: Boolean

    fun reply(request: ChatRequest): Flow<String>
}
