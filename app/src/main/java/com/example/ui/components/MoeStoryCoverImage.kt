package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MoeStoryCoverImage(
    @DrawableRes coverResId: Int,
    coverFilePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val fileBitmap = produceState<ImageBitmap?>(initialValue = null, coverFilePath) {
        value = if (coverFilePath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                val f = File(coverFilePath)
                if (!f.exists() || !f.isFile) return@withContext null
                runCatching {
                    BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }

    val loaded = fileBitmap.value
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(id = coverResId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}
