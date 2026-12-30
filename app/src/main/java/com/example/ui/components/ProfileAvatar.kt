package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfilePhotoStore
import com.example.domain.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Displays the user's chosen profile photo (custom gallery image or cached Google profile
 * picture) downsampled safely off the main thread, falling back to a monogram gradient circle.
 */
@Composable
fun ProfileAvatar(
    profile: UserProfile,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
    borderWidth: Dp = 2.dp
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme

    val imageBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = profile.useGooglePhoto,
        key2 = profile.customPhotoUpdatedAt,
        key3 = profile.googlePhotoUpdatedAt
    ) {
        value = withContext(Dispatchers.IO) {
            val targetFile: File? = when {
                profile.useGooglePhoto -> ProfilePhotoStore.googlePhotoFile(context).takeIf { it.exists() }
                else -> ProfilePhotoStore.customPhotoFile(context).takeIf { it.exists() }
                    ?: ProfilePhotoStore.googlePhotoFile(context).takeIf { it.exists() && profile.googlePhotoUpdatedAt > 0L }
            }
            targetFile?.let { decodeSampledBitmap(it, maxDimPx = 512)?.asImageBitmap() }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(cs.primaryContainer, cs.secondaryContainer)
                )
            )
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = imageBitmap
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = profile.initials,
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.Bold,
                color = cs.onPrimaryContainer
            )
        }
    }
}

private fun decodeSampledBitmap(file: File, maxDimPx: Int): android.graphics.Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sample = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / sample > maxDimPx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(file.absolutePath, opts)
    }.getOrNull()
}
