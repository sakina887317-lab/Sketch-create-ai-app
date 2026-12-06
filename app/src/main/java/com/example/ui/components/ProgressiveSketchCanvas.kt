package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.data.model.SketchStroke
import com.example.data.model.TutorialStep
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7GreyLine
import com.example.ui.theme.M7RoyalBlue
import com.example.util.ImageUtils

private fun buildSmoothPath(
    stroke: SketchStroke,
    width: Float,
    height: Float
): Path {
    val path = Path()
    val pts = stroke.points
    if (pts.isEmpty()) return path
    val sx = width / 1000f
    val sy = height / 1000f

    path.moveTo(pts[0].x * sx, pts[0].y * sy)
    for (i in 1 until pts.size) {
        val prev = pts[i - 1]
        val curr = pts[i]
        val midX = ((prev.x + curr.x) / 2f) * sx
        val midY = ((prev.y + curr.y) / 2f) * sy
        path.quadraticTo(prev.x * sx, prev.y * sy, midX, midY)
    }
    val last = pts.last()
    path.lineTo(last.x * sx, last.y * sy)
    if (stroke.closed) {
        path.close()
    }
    return path
}

@Composable
fun ProgressiveSketchCanvas(
    steps: List<TutorialStep>,
    currentStepIndex: Int,
    isPlaying: Boolean,
    replayTrigger: Int,
    referenceBitmap: Bitmap? = null,
    referenceOpacity: Float = 0.22f,
    modifier: Modifier = Modifier
) {
    var animProgress by remember(currentStepIndex, replayTrigger) { mutableFloatStateOf(0f) }

    LaunchedEffect(currentStepIndex, replayTrigger, isPlaying) {
        if (animProgress >= 1f) return@LaunchedEffect
        var lastNanos = 0L
        val durationNanos = 1_650_000_000L
        while (isPlaying && animProgress < 1f) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos).coerceAtLeast(0L)
                    animProgress = (animProgress + dt.toFloat() / durationNanos.toFloat()).coerceAtMost(1f)
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.5.dp, M7CardBorder, RoundedCornerShape(20.dp))
    ) {
        if (referenceBitmap != null && referenceOpacity > 0.01f) {
            Image(
                bitmap = referenceBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(referenceOpacity)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle sketchbook graph lines
            val gridStep = size.minDimension / 10f
            val gridColor = Color(0xFFF1F5FB)
            var gx = gridStep
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = gridStep
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // 1. Completed previous steps in light grey
            val safeIndex = currentStepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
            for (i in 0 until safeIndex) {
                val prevStep = steps[i]
                for (stroke in prevStep.strokes) {
                    val path = buildSmoothPath(stroke, size.width, size.height)
                    val effect = if (stroke.dashed) {
                        PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    } else null
                    drawPath(
                        path = path,
                        color = if (stroke.dashed) Color(0xFFCFD8DC) else M7GreyLine,
                        style = Stroke(
                            width = (stroke.strokeWidth * (size.minDimension / 420f)).coerceIn(2f, 9f),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = effect
                        )
                    )
                }
            }

            // 2. Current step newly added strokes highlighted in Royal Blue + animated
            val activeStep = steps.getOrNull(safeIndex) ?: return@Canvas
            val activeStrokes = activeStep.strokes
            if (activeStrokes.isEmpty()) return@Canvas

            val totalStrokes = activeStrokes.size
            val scaledProgress = animProgress * totalStrokes

            for (sIdx in activeStrokes.indices) {
                val strokeProgress = (scaledProgress - sIdx).coerceIn(0f, 1f)
                if (strokeProgress <= 0f) continue

                val stroke = activeStrokes[sIdx]
                val fullPath = buildSmoothPath(stroke, size.width, size.height)
                val measure = PathMeasure()
                measure.setPath(fullPath, false)
                val partialPath = Path()
                measure.getSegment(0f, measure.length * strokeProgress, partialPath, true)

                val effect = if (stroke.dashed) {
                    PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                } else null

                drawPath(
                    path = partialPath,
                    color = M7RoyalBlue,
                    style = Stroke(
                        width = ((stroke.strokeWidth + 1.2f) * (size.minDimension / 400f)).coerceIn(3f, 12f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = effect
                    )
                )

                // Draw active blue pencil-tip indicator while animating
                if (strokeProgress in 0.02f..0.98f && measure.length > 0f) {
                    val tipPos = measure.getPosition(measure.length * strokeProgress)
                    drawCircle(
                        color = Color(0x331565C0),
                        radius = 16f,
                        center = tipPos
                    )
                    drawCircle(
                        color = M7RoyalBlue,
                        radius = 7f,
                        center = tipPos
                    )
                }
            }
        }
    }
}

@Composable
fun TutorialPreviewThumb(
    steps: List<TutorialStep>,
    previewImageBase64: String? = null,
    accentColor: Color = M7RoyalBlue,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = remember(previewImageBase64) {
        ImageUtils.decodeBase64Bitmap(previewImageBase64)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF7FAFF))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
    ) {
        if (decodedBitmap != null) {
            Image(
                bitmap = decodedBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (step in steps) {
                    for (stroke in step.strokes) {
                        val path = buildSmoothPath(stroke, size.width, size.height)
                        val color = if (stroke.dashed) {
                            Color(0xFFD6E2F0)
                        } else {
                            accentColor.copy(alpha = 0.88f)
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(
                                width = (stroke.strokeWidth * (size.minDimension / 440f)).coerceIn(1.5f, 5.5f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = if (stroke.dashed) {
                                    PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                } else null
                            )
                        )
                    }
                }
            }
        }
    }
}
