package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MoeCoralSoft
import com.example.ui.theme.MoeGoldSoft
import com.example.ui.theme.MoeIndigoSoft
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTealSoft
import com.example.ui.theme.PlusJakartaDisplay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ChildAvatarThumbnail(
    name: String,
    avatarFilePath: String?,
    pickedPhotoUri: Uri? = null,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmapState = produceState<ImageBitmap?>(initialValue = null, avatarFilePath, pickedPhotoUri) {
        value = withContext(Dispatchers.IO) {
            when {
                pickedPhotoUri != null -> decodeSampledUri(context, pickedPhotoUri, 256)
                !avatarFilePath.isNullOrBlank() -> decodeSampledFile(avatarFilePath, 256)
                else -> null
            }
        }
    }

    val palette = listOf(MoeGoldSoft, MoeTealSoft, MoeCoralSoft, MoeIndigoSoft)
    val bgColor = palette[kotlin.math.abs(name.hashCode()) % palette.size]
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(if (bitmapState.value != null) Color.White else bgColor),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = bitmapState.value
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = stringResource(R.string.cd_child_avatar, name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initial,
                fontFamily = PlusJakartaDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MoeNavy,
            )
        }
    }
}

private fun decodeSampledFile(path: String, reqSize: Int): ImageBitmap? {
    val file = File(path)
    if (!file.exists()) return null
    return runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)
        opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, reqSize)
        opts.inJustDecodeBounds = false
        BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
    }.getOrNull()
}

private fun decodeSampledUri(context: Context, uri: Uri, reqSize: Int): ImageBitmap? {
    return runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
        opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, reqSize)
        opts.inJustDecodeBounds = false
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
        }
    }.getOrNull()
}

private fun calculateInSampleSize(width: Int, height: Int, reqSize: Int): Int {
    var inSampleSize = 1
    if (height > reqSize || width > reqSize) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / inSampleSize >= reqSize && halfWidth / inSampleSize >= reqSize) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}
