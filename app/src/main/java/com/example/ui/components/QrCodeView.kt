package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.util.QrCodeEncoder

@Composable
fun QrCodeView(
    data: String,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    darkColor: Color = Color(0xFF0F172A),
    lightColor: Color = Color.White
) {
    val qr = remember(data) {
        try {
            QrCodeEncoder.encode(data)
        } catch (e: Exception) {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(lightColor)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (qr != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(1f)
            ) {
                val matrixSize = qr.size
                val cellSize = this.size.width / matrixSize
                val cornerRadius = cellSize * 0.25f

                for (r in 0 until matrixSize) {
                    for (c in 0 until matrixSize) {
                        if (qr.modules[r][c]) {
                            val isFinder = (r < 7 && c < 7) ||
                                           (r < 7 && c >= matrixSize - 7) ||
                                           (r >= matrixSize - 7 && c < 7)

                            val moduleColor = if (isFinder) darkColor else darkColor

                            drawRoundRect(
                                color = moduleColor,
                                topLeft = Offset(c * cellSize, r * cellSize),
                                size = Size(cellSize + 0.2f, cellSize + 0.2f),
                                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                            )
                        }
                    }
                }
            }
        }
    }
}
