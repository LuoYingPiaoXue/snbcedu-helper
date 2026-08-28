package com.snbc.eduhelper.ui.common

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ImageCropper(
    imageBitmap: ImageBitmap?,
    aspectRatio: Float,
    onCropConfirmed: (ByteArray) -> Unit,
    onDismiss: () -> Unit
) {
    if (imageBitmap == null) return

    val coroutineScope = rememberCoroutineScope()
    var containerSize by remember { mutableStateOf(Size.Zero) }
    val density = LocalDensity.current
    var isCropping by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isCropping) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { containerSize = it.size.toSize() }
        ) {
            val cw = constraints.maxWidth.toFloat()
            val ch = constraints.maxHeight.toFloat()

            val buttonAreaHeight = with(density) { 120.dp.toPx() }
            val topPadding = with(density) { 60.dp.toPx() }
            val availableHeight = ch - buttonAreaHeight - topPadding

            val cropWidthCandidate = cw * 0.80f
            val cropHeightCandidate = cropWidthCandidate / aspectRatio

            val (cropWidth, cropHeight) = if (cropHeightCandidate > availableHeight) {
                val h = availableHeight * 0.90f
                Pair(h * aspectRatio, h)
            } else {
                Pair(cropWidthCandidate, cropHeightCandidate)
            }

            val cropRect = Rect(
                left = (cw - cropWidth) / 2,
                top = topPadding + (availableHeight - cropHeight) / 2,
                right = (cw + cropWidth) / 2,
                bottom = topPadding + (availableHeight + cropHeight) / 2
            )

            LaunchedEffect(imageBitmap, containerSize) {
                if (containerSize != Size.Zero) {
                    val imgW = imageBitmap.width.toFloat()
                    val imgH = imageBitmap.height.toFloat()
                    scale = max(cropWidth / imgW, cropHeight / imgH)
                    val centerX = cropRect.left + cropWidth / 2
                    val centerY = cropRect.top + cropHeight / 2
                    offset = Offset(centerX - cw / 2, centerY - ch / 2)
                }
            }

            fun constrainOffset(newOffset: Offset, newScale: Float): Offset {
                val imgW = imageBitmap.width * newScale
                val imgH = imageBitmap.height * newScale
                val minX = cropRect.right - (cw + imgW) / 2
                val maxX = cropRect.left - (cw - imgW) / 2
                val minY = cropRect.bottom - (ch + imgH) / 2
                val maxY = cropRect.top - (ch - imgH) / 2
                return Offset(
                    newOffset.x.coerceIn(min(minX, maxX), max(minX, maxX)),
                    newOffset.y.coerceIn(min(minY, maxY), max(minY, maxY))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(imageBitmap) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            if (!isCropping) {
                                val minScale = max(cropWidth / imageBitmap.width, cropHeight / imageBitmap.height)
                                val newScale = (scale * zoom).coerceAtLeast(minScale)
                                scale = newScale
                                offset = constrainOffset(offset + pan, newScale)
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val imgW = imageBitmap.width * scale
                    val imgH = imageBitmap.height * scale
                    val startX = (cw - imgW) / 2 + offset.x
                    val startY = (ch - imgH) / 2 + offset.y

                    drawImage(
                        image = imageBitmap,
                        dstOffset = IntOffset(startX.roundToInt(), startY.roundToInt()),
                        dstSize = IntSize(imgW.roundToInt(), imgH.roundToInt())
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply { addRect(cropRect) }
                    clipPath(path, clipOp = ClipOp.Difference) {
                        drawRect(Color.Black.copy(alpha = 0.75f))
                    }
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(cropRect.left.roundToInt(), cropRect.top.roundToInt()) }
                        .size(with(density) { cropWidth.toDp() }, with(density) { cropHeight.toDp() })
                        .border(1.5.dp, Color.White.copy(alpha = 0.85f))
                )
            }

            // Bottom Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    enabled = !isCropping,
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        color = Color(0xFF333333),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("取消", color = Color.White)
                }

                Button(
                    enabled = !isCropping,
                    onClick = {
                        coroutineScope.launch {
                            isCropping = true
                            val imgW = imageBitmap.width * scale
                            val imgH = imageBitmap.height * scale
                            val imgStartX = (cw - imgW) / 2 + offset.x
                            val imgStartY = (ch - imgH) / 2 + offset.y

                            val srcLeft = max(0, ((cropRect.left - imgStartX) / scale).roundToInt())
                            val srcTop = max(0, ((cropRect.top - imgStartY) / scale).roundToInt())
                            val srcW = (cropWidth / scale).roundToInt()
                            val srcH = (cropHeight / scale).roundToInt()

                            val croppedBytes = withContext(Dispatchers.Default) {
                                val androidBitmap = imageBitmap.asAndroidBitmap()
                                val safeLeft = srcLeft.coerceIn(0, androidBitmap.width - 1)
                                val safeTop = srcTop.coerceIn(0, androidBitmap.height - 1)
                                val safeWidth = srcW.coerceAtLeast(1).coerceAtMost(androidBitmap.width - safeLeft)
                                val safeHeight = srcH.coerceAtLeast(1).coerceAtMost(androidBitmap.height - safeTop)

                                val cropped = Bitmap.createBitmap(androidBitmap, safeLeft, safeTop, safeWidth, safeHeight)
                                ByteArrayOutputStream().use { stream ->
                                    cropped.compress(Bitmap.CompressFormat.JPEG, 90, stream)
                                    stream.toByteArray()
                                }
                            }

                            isCropping = false
                            onCropConfirmed(croppedBytes)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isCropping) "正在裁剪..." else "确认裁剪并设为壁纸")
                }
            }
        }
    }
}
}


