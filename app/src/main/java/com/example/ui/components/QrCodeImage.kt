package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.util.QrCodeGenerator

@Composable
fun QrCodeImage(
    payload: String,
    size: Dp = 180.dp,
    modifier: Modifier = Modifier,
    fgColor: Int = android.graphics.Color.BLACK,
    bgColor: Int = android.graphics.Color.WHITE
) {
    val bitmap: Bitmap? = remember(payload, size, fgColor, bgColor) {
        try {
            QrCodeGenerator.generateQrBitmap(
                content = payload,
                width = 360,
                height = 360,
                fgColor = fgColor,
                bgColor = bgColor
            )
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Physical Card QR Code",
                modifier = Modifier.size(size - 12.dp)
            )
        }
    }
}
