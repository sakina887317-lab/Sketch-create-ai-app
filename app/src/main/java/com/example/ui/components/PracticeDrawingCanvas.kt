package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.data.model.CanvasStroke
import com.example.data.model.DrawingTool
import com.example.data.model.SketchPoint
import com.example.data.model.TutorialStep
import com.example.ui.theme.M7CardBorder

@Composable
fun PracticeDrawingCanvas(
    strokes: List<CanvasStroke>,
    activeColorArgb: Long,
    activeBrushSize: Float,
    activeTool: DrawingTool,
    panMode: Boolean,
    zoomScale: Float,
    panOffset: Offset,
    onPanChange: (Offset) -> Unit,
    onStrokeCompleted: (CanvasStroke) -> Unit,
    guideSteps: List<TutorialStep> = emptyList(),
    referenceBitmap: Bitmap? = null,
    guideOpacity: Float = 0.25f,
    modifier: Modifier = Modifier
) {
    val activePoints = remember { mutableStateListOf<SketchPoint>() }
    val currentColor by rememberUpdatedState(activeColorArgb)
    val currentBrushSize by rememberUpdatedState(activeBrushSize)
    val currentTool by rememberUpdatedState(activeTool)
    val isPanMode by rememberUpdatedState(panMode)
    val currentZoom by rememberUpdatedState(zoomScale)
    val currentPan by rememberUpdatedState(panOffset)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.5.dp, M7CardBorder, RoundedCornerShape(20.dp))
            .clipToBounds()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = zoomScale,
                    scaleY = zoomScale,
                    translationX = panOffset.x,
                    translationY = panOffset.y
                )
        ) {
            if (referenceBitmap != null && guideOpacity > 0.01f) {
                Image(
                    bitmap = referenceBitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(guideOpacity)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isPanMode, currentZoom) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (!isPanMode) {
                                    activePoints.clear()
                                    val nx = (offset.x / size.width.toFloat() * 1000f).coerceIn(0f, 1000f)
                                    val ny = (offset.y / size.height.toFloat() * 1000f).coerceIn(0f, 1000f)
                                    activePoints.add(SketchPoint(nx, ny))
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (isPanMode) {
                                    onPanChange(currentPan + dragAmount * currentZoom)
                                } else {
                                    val nx = (change.position.x / size.width.toFloat() * 1000f).coerceIn(0f, 1000f)
                                    val ny = (change.position.y / size.height.toFloat() * 1000f).coerceIn(0f, 1000f)
                                    activePoints.add(SketchPoint(nx, ny))
                                }
                            },
                            onDragEnd = {
                                if (!isPanMode && activePoints.isNotEmpty()) {
                                    onStrokeCompleted(
                                        CanvasStroke(
                                            points = activePoints.toList(),
                                            colorArgb = currentColor,
                                            strokeWidth = currentBrushSize,
                                            tool = currentTool
                                        )
                                    )
                                    activePoints.clear()
                                }
                            },
                            onDragCancel = {
                                activePoints.clear()
                            }
                        )
                    }
            ) {
                val sx = size.width / 1000f
                val sy = size.height / 1000f
                val avgScale = (sx + sy) / 2f

                // Optional tutorial tracing guide overlay
                if (guideSteps.isNotEmpty() && guideOpacity > 0.01f) {
                    for (step in guideSteps) {
                        for (gStroke in step.strokes) {
                            if (gStroke.points.size < 2) continue
                            val gPath = Path().apply {
                                moveTo(gStroke.points[0].x * sx, gStroke.points[0].y * sy)
                                for (i in 1 until gStroke.points.size) {
                                    val p0 = gStroke.points[i - 1]
                                    val p1 = gStroke.points[i]
                                    quadraticTo(
                                        p0.x * sx,
                                        p0.y * sy,
                                        ((p0.x + p1.x) / 2f) * sx,
                                        ((p0.y + p1.y) / 2f) * sy
                                    )
                                }
                                lineTo(gStroke.points.last().x * sx, gStroke.points.last().y * sy)
                                if (gStroke.closed) close()
                            }
                            drawPath(
                                path = gPath,
                                color = Color(0xFF1565C0).copy(alpha = guideOpacity),
                                style = Stroke(
                                    width = 3.5f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                )
                            )
                        }
                    }
                }

                // Draw committed strokes
                for (stroke in strokes) {
                    drawCanvasStroke(stroke, sx, sy, avgScale)
                }

                // Draw active in-progress finger stroke
                if (activePoints.isNotEmpty()) {
                    drawCanvasStroke(
                        CanvasStroke(
                            points = activePoints.toList(),
                            colorArgb = currentColor,
                            strokeWidth = currentBrushSize,
                            tool = currentTool
                        ),
                        sx,
                        sy,
                        avgScale
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCanvasStroke(
    stroke: CanvasStroke,
    sx: Float,
    sy: Float,
    avgScale: Float
) {
    val pts = stroke.points
    if (pts.isEmpty()) return
    val color = if (stroke.tool == DrawingTool.ERASER) {
        Color.White
    } else {
        val base = Color(stroke.colorArgb.toInt())
        if (stroke.tool == DrawingTool.BRUSH) base.copy(alpha = 0.85f) else base
    }
    val width = (stroke.strokeWidth * avgScale * when (stroke.tool) {
        DrawingTool.PENCIL -> 1.0f
        DrawingTool.BRUSH -> 1.85f
        DrawingTool.ERASER -> 2.4f
    }).coerceAtLeast(2f)

    if (pts.size == 1) {
        drawCircle(
            color = color,
            radius = width / 2f,
            center = Offset(pts[0].x * sx, pts[0].y * sy)
        )
        return
    }

    val path = Path().apply {
        moveTo(pts[0].x * sx, pts[0].y * sy)
        for (i in 1 until pts.size) {
            val prev = pts[i - 1]
            val curr = pts[i]
            quadraticTo(
                prev.x * sx,
                prev.y * sy,
                ((prev.x + curr.x) / 2f) * sx,
                ((prev.y + curr.y) / 2f) * sy
            )
        }
        lineTo(pts.last().x * sx, pts.last().y * sy)
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = width,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
