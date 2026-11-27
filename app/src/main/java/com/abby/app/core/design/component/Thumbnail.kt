package com.abby.app.core.design.component

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.core.net.toUri
import com.abby.app.R
import com.abby.app.core.design.theme.AbbyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A small square preview of a content:// image, decoded off the main thread
 * at display size. Shows a placeholder while loading or if access was lost.
 */
@Composable
fun ImageThumbnail(
    uri: String,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = AbbyTheme.shapes.small,
) {
    val context = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val image by produceState<ImageBitmap?>(null, uri, px) {
        value = withContext(Dispatchers.IO) { runCatching { loadThumbnail(context, uri.toUri(), px) }.getOrNull() }
    }
    Box(
        modifier.size(size).clip(shape).background(AbbyTheme.colors.surfaceSunken),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = image
        if (loaded != null) {
            Image(loaded, contentDescription, Modifier.size(size), contentScale = ContentScale.Crop)
        } else {
            Icon(
                painterResource(R.drawable.ic_image),
                contentDescription = contentDescription,
                tint = AbbyTheme.colors.iconSecondary,
                modifier = Modifier.size(size / 3),
            )
        }
    }
}

private fun loadThumbnail(context: Context, uri: Uri, px: Int): ImageBitmap {
    val resolver = context.contentResolver
    val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= 29) {
        resolver.loadThumbnail(uri, Size(px, px), null)
    } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= px && bounds.outHeight / (sample * 2) >= px) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        checkNotNull(resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) })
    }
    return bitmap.asImageBitmap()
}
