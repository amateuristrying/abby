package com.abby.app.feature.composer

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abby.app.R

/** Maximum photos on one message. */
const val MaxAttachments = 4

/** System-provided inputs for the composer. No permissions needed for either. */
class ComposerInputs internal constructor(
    val pickPhotos: () -> Unit,
    val startVoice: () -> Unit,
)

/**
 * - Photos: the system Photo Picker (images only; the app gets access to just
 *   what the user picks).
 * - Voice: the system speech recogniser (`RecognizerIntent`). The recogniser
 *   app records audio, so Abby needs no microphone permission. If the phone
 *   has none, [onVoiceUnavailable] is called instead.
 */
@Composable
fun rememberComposerInputs(
    onPhotosPicked: (List<String>) -> Unit,
    onDictation: (String) -> Unit,
    onVoiceUnavailable: () -> Unit,
): ComposerInputs {
    val context = LocalContext.current
    val photos by rememberUpdatedState(onPhotosPicked)
    val dictation by rememberUpdatedState(onDictation)
    val unavailable by rememberUpdatedState(onVoiceUnavailable)
    val prompt = stringResource(R.string.composer_voice_prompt)

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MaxAttachments),
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        // The picker's grant ends with this activity; keep read access so the
        // photo still shows after the app is closed and reopened.
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        photos(uris.map { it.toString() })
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()?.takeIf { it.isNotBlank() }?.let(dictation)
        }
    }

    return remember(photoLauncher, voiceLauncher, prompt) {
        ComposerInputs(
            pickPhotos = {
                photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            startVoice = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
                if (intent.resolveActivity(context.packageManager) == null) {
                    unavailable()
                } else {
                    try {
                        voiceLauncher.launch(intent)
                    } catch (_: ActivityNotFoundException) {
                        unavailable()
                    }
                }
            },
        )
    }
}
