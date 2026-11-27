package com.abby.app.data.chat

import com.abby.app.domain.chat.ChatEngine
import com.abby.app.domain.chat.ChatRequest
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** The words the preview engine uses, from string resources (so they can be translated). */
data class PreviewCopy(
    /** Opening line, always first, saying this isn't a real answer. */
    val lead: String,
    /** Per-mode sentence; `%1$s` is a short quote of what the user said. */
    val byMode: Map<SessionMode, String>,
    /** Added when the user attached photos. */
    val photos: String,
    /** Used instead of a quote when the user sent only photos. */
    val photosOnlyQuote: String,
)

/**
 * Stands in for a model until Phase 3. It doesn't understand anything: it
 * streams a fixed, clearly-labelled reply shaped by the session's mode, so
 * the conversation screen (streaming, stop, retry, copy) can be built and
 * tested for real. Its messages are marked `preview = true` and the UI says so.
 *
 * In debug builds a message containing [FAIL_TAG] makes it fail part-way, to
 * exercise the error and retry path by hand.
 */
class PreviewChatEngine(
    private val copy: PreviewCopy,
    private val allowFailTag: Boolean,
    private val firstPieceDelayMs: Long = 650,
    private val pieceDelayMs: Long = 32,
) : ChatEngine {

    override val isPreview: Boolean = true

    override fun reply(request: ChatRequest): Flow<String> = flow {
        val asked = request.history.lastOrNull { it.author == Author.User }
        val text = asked?.text.orEmpty()
        val quote = if (text.isBlank()) copy.photosOnlyQuote else shorten(text)
        val body = buildString {
            append(copy.lead)
            append("\n\n")
            append(copy.byMode.getValue(request.mode).replace("%1\$s", quote))
            if (asked?.attachments?.isNotEmpty() == true) append("\n\n").append(copy.photos)
        }
        val fail = allowFailTag && text.contains(FAIL_TAG)

        delay(firstPieceDelayMs)
        val pieces = pieces(body)
        pieces.forEachIndexed { i, piece ->
            if (fail && i == pieces.size / 2) error("Preview engine: simulated failure")
            emit(piece)
            delay(pieceDelayMs + (i % 5) * 9L)
        }
    }

    companion object {
        const val FAIL_TAG = "#fail"

        /** Up to ~8 words of the first line, so the quote stays readable. */
        internal fun shorten(text: String): String {
            val line = text.trim().lineSequence().first()
            val words = line.split(Regex("\\s+"))
            return if (words.size <= 8) line else words.take(8).joinToString(" ") + "…"
        }

        /** Word-sized pieces that keep their trailing spaces and line breaks. */
        internal fun pieces(text: String): List<String> = Regex("\\S+\\s*|\\s+").findAll(text).map { it.value }.toList()
    }
}
