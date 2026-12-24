package com.mousammohan.paymesh.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val LocalPhoto = compositionLocalOf<Bitmap?> { null }

@Composable
internal fun ProfileAvatar(size: Dp, choose: () -> Unit) {
    val photo = LocalPhoto.current
    if (photo == null) MonogramAvatar("PM", size = size, filledAmber = true, onClick = choose)
    else Image(photo.asImageBitmap(), "Profile photo", Modifier.size(size).clip(CircleShape).clickable(onClick = choose),
        contentScale = ContentScale.Crop)
}

internal suspend fun profileImage(context: Context, uri: Uri? = null): Bitmap? = withContext(Dispatchers.IO) {
    val file = context.getFileStreamPath("profile.jpg")
    if (uri == null) return@withContext if (file.isFile) BitmapFactory.decodeFile(file.path) else null
    require(uri.scheme == "content")
    val image = android.graphics.ImageDecoder.decodeBitmap(
        android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
    ) { decoder, info, _ ->
        val factor = maxOf(1, maxOf(info.size.width, info.size.height) / 300)
        decoder.setTargetSampleSize(factor)
        decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
    }
    file.outputStream().use { check(image.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
    image
}
