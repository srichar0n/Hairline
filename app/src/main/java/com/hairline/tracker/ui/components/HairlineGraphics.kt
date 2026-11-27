package com.hairline.tracker.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hairline.tracker.data.PhotoAngle
import com.hairline.tracker.ui.theme.CyanGlow
import com.hairline.tracker.ui.theme.EmeraldPrimary
import com.hairline.tracker.ui.theme.TealAccent

@Composable
fun HairlineLogo(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            // Deep emerald-obsidian badge background
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF071B20), Color(0xFF0E3A36))
                ),
                radius = minOf(w, h) * 0.48f,
                center = Offset(cx, cy)
            )

            // Outer precision scan ring
            drawCircle(
                color = TealAccent,
                radius = minOf(w, h) * 0.36f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
            )

            // Stylized hairline contour arc
            val arcPath = Path().apply {
                moveTo(cx - w * 0.22f, cy - h * 0.07f)
                cubicTo(
                    cx - w * 0.16f, cy - h * 0.21f,
                    cx - w * 0.08f, cy - h * 0.16f,
                    cx, cy - h * 0.16f
                )
                cubicTo(
                    cx + w * 0.08f, cy - h * 0.16f,
                    cx + w * 0.16f, cy - h * 0.21f,
                    cx + w * 0.22f, cy - h * 0.07f
                )
            }
            drawPath(
                path = arcPath,
                color = Color.White,
                style = Stroke(width = w * 0.048f, cap = StrokeCap.Round)
            )

            // Growth stem
            drawLine(
                color = EmeraldPrimary,
                start = Offset(cx, cy - h * 0.15f),
                end = Offset(cx, cy + h * 0.20f),
                strokeWidth = w * 0.042f,
                cap = StrokeCap.Round
            )

            // Upward growth chevron
            val chevron = Path().apply {
                moveTo(cx - w * 0.10f, cy + h * 0.05f)
                lineTo(cx, cy - h * 0.05f)
                lineTo(cx + w * 0.10f, cy + h * 0.05f)
            }
            drawPath(
                path = chevron,
                color = TealAccent,
                style = Stroke(
                    width = w * 0.042f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        tonalElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun AdherenceRing(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 9.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, CyanGlow, EmeraldPrimary, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AngleSilhouetteGraphic(
    angle: PhotoAngle,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    lineColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)

        when (angle) {
            PhotoAngle.FRONT_HAIRLINE -> {
                // Head oval
                drawOval(
                    color = lineColor,
                    topLeft = Offset(cx - w * 0.28f, cy - h * 0.36f),
                    size = Size(w * 0.56f, h * 0.72f),
                    style = stroke
                )
                // Highlighted M-shaped hairline arc
                val path = Path().apply {
                    moveTo(cx - w * 0.22f, cy - h * 0.14f)
                    quadraticTo(cx - w * 0.10f, cy - h * 0.26f, cx, cy - h * 0.20f)
                    quadraticTo(cx + w * 0.10f, cy - h * 0.26f, cx + w * 0.22f, cy - h * 0.14f)
                }
                drawPath(path, color = accentColor, style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))
            }

            PhotoAngle.LEFT_TEMPLE, PhotoAngle.RIGHT_TEMPLE -> {
                val dir = if (angle == PhotoAngle.LEFT_TEMPLE) 1f else -1f
                // Side profile head
                val profile = Path().apply {
                    moveTo(cx - dir * w * 0.18f, cy - h * 0.34f)
                    quadraticTo(cx + dir * w * 0.26f, cy - h * 0.34f, cx + dir * w * 0.24f, cy + h * 0.05f)
                    quadraticTo(cx + dir * w * 0.22f, cy + h * 0.34f, cx - dir * w * 0.10f, cy + h * 0.34f)
                    quadraticTo(cx - dir * w * 0.26f, cy + h * 0.10f, cx - dir * w * 0.18f, cy - h * 0.34f)
                }
                drawPath(profile, color = lineColor, style = stroke)
                // Temple highlight
                drawCircle(
                    color = accentColor.copy(alpha = 0.28f),
                    radius = w * 0.14f,
                    center = Offset(cx + dir * w * 0.08f, cy - h * 0.14f)
                )
                drawCircle(
                    color = accentColor,
                    radius = w * 0.14f,
                    center = Offset(cx + dir * w * 0.08f, cy - h * 0.14f),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            PhotoAngle.CROWN -> {
                // Overhead head circle
                drawCircle(
                    color = lineColor,
                    radius = minOf(w, h) * 0.34f,
                    center = Offset(cx, cy),
                    style = stroke
                )
                // Target crown whorl rings
                drawCircle(
                    color = accentColor.copy(alpha = 0.24f),
                    radius = minOf(w, h) * 0.16f,
                    center = Offset(cx, cy - h * 0.04f)
                )
                drawCircle(
                    color = accentColor,
                    radius = minOf(w, h) * 0.16f,
                    center = Offset(cx, cy - h * 0.04f),
                    style = Stroke(width = 2.5.dp.toPx())
                )
                drawCircle(
                    color = accentColor,
                    radius = 3.dp.toPx(),
                    center = Offset(cx, cy - h * 0.04f)
                )
            }

            PhotoAngle.TOP -> {
                // Overhead oval
                drawOval(
                    color = lineColor,
                    topLeft = Offset(cx - w * 0.26f, cy - h * 0.36f),
                    size = Size(w * 0.52f, h * 0.72f),
                    style = stroke
                )
                // Mid-scalp part line
                drawLine(
                    color = accentColor,
                    start = Offset(cx, cy - h * 0.26f),
                    end = Offset(cx, cy + h * 0.22f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun TrendSparklineChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = TealAccent
) {
    val safeValues = if (values.isEmpty()) listOf(0f, 0f) else values
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 10.dp.toPx()
            val padY = 10.dp.toPx()
            val usableW = (w - padX * 2).coerceAtLeast(1f)
            val usableH = (h - padY * 2).coerceAtLeast(1f)

            // Subtle horizontal guide lines
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = padY + usableH * frac
                drawLine(
                    color = gridColor,
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = safeValues.mapIndexed { idx, v ->
                val x = if (safeValues.size == 1) w / 2f else padX + usableW * (idx.toFloat() / (safeValues.size - 1))
                val y = padY + usableH * (1f - v.coerceIn(0f, 1f))
                Offset(x, y)
            }

            if (points.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(points.last().x, h - padY)
                    lineTo(points.first().x, h - padY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.32f), Color.Transparent),
                        startY = padY,
                        endY = h
                    )
                )
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            points.forEach { pt ->
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 1.8.dp.toPx(), center = pt)
            }
        }
        if (labels.isNotEmpty()) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                labels.forEach { lbl ->
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ScaleDiagramGraphic(
    stageId: String,
    modifier: Modifier = Modifier,
    hairColor: Color = MaterialTheme.colorScheme.primary,
    scalpColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    outlineColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        val headLeft = cx - w * 0.30f
        val headTop = cy - h * 0.38f
        val headW = w * 0.60f
        val headH = h * 0.76f

        // Nose indicator at top (overhead view: top = front)
        val nosePath = Path().apply {
            moveTo(cx - w * 0.05f, headTop + 2.dp.toPx())
            lineTo(cx, headTop - h * 0.06f)
            lineTo(cx + w * 0.05f, headTop + 2.dp.toPx())
        }
        drawPath(nosePath, color = outlineColor, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))

        // Base scalp oval
        drawOval(
            color = scalpColor,
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH)
        )

        // Hair coverage region depending on stage
        when (stageId) {
            "NW_1" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.06f),
                    size = Size(headW - w * 0.06f, headH - h * 0.08f)
                )
            }
            "NW_2" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.08f),
                    size = Size(headW - w * 0.06f, headH - h * 0.10f)
                )
                // Mild triangular temple notches
                val leftNotch = Path().apply {
                    moveTo(headLeft + w * 0.03f, headTop + h * 0.06f)
                    lineTo(headLeft + w * 0.18f, headTop + h * 0.06f)
                    lineTo(headLeft + w * 0.09f, headTop + h * 0.22f)
                    close()
                }
                val rightNotch = Path().apply {
                    moveTo(headLeft + headW - w * 0.03f, headTop + h * 0.06f)
                    lineTo(headLeft + headW - w * 0.18f, headTop + h * 0.06f)
                    lineTo(headLeft + headW - w * 0.09f, headTop + h * 0.22f)
                    close()
                }
                drawPath(leftNotch, color = scalpColor)
                drawPath(rightNotch, color = scalpColor)
            }
            "NW_3" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.10f),
                    size = Size(headW - w * 0.06f, headH - h * 0.12f)
                )
                // Deeper M-shape temple recession
                val leftNotch = Path().apply {
                    moveTo(headLeft + w * 0.03f, headTop + h * 0.06f)
                    lineTo(headLeft + w * 0.22f, headTop + h * 0.06f)
                    lineTo(headLeft + w * 0.13f, headTop + h * 0.34f)
                    close()
                }
                val rightNotch = Path().apply {
                    moveTo(headLeft + headW - w * 0.03f, headTop + h * 0.06f)
                    lineTo(headLeft + headW - w * 0.22f, headTop + h * 0.06f)
                    lineTo(headLeft + headW - w * 0.13f, headTop + h * 0.34f)
                    close()
                }
                drawPath(leftNotch, color = scalpColor)
                drawPath(rightNotch, color = scalpColor)
            }
            "NW_4" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.14f),
                    size = Size(headW - w * 0.06f, headH - h * 0.16f)
                )
                // Deep frontal recession + distinct crown spot
                drawRect(
                    color = scalpColor,
                    topLeft = Offset(headLeft + w * 0.08f, headTop + h * 0.05f),
                    size = Size(headW - w * 0.16f, h * 0.24f)
                )
                drawCircle(
                    color = scalpColor,
                    radius = w * 0.11f,
                    center = Offset(cx, cy + h * 0.16f)
                )
            }
            "NW_5" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.16f),
                    size = Size(headW - w * 0.06f, headH - h * 0.18f)
                )
                // Larger frontal + crown zones leaving narrow bridge
                drawOval(
                    color = scalpColor,
                    topLeft = Offset(cx - w * 0.17f, headTop + h * 0.06f),
                    size = Size(w * 0.34f, h * 0.30f)
                )
                drawCircle(
                    color = scalpColor,
                    radius = w * 0.15f,
                    center = Offset(cx, cy + h * 0.15f)
                )
            }
            "NW_6" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.16f),
                    size = Size(headW - w * 0.06f, headH - h * 0.18f)
                )
                // Merged frontal + crown bald region
                drawOval(
                    color = scalpColor,
                    topLeft = Offset(cx - w * 0.19f, headTop + h * 0.10f),
                    size = Size(w * 0.38f, h * 0.50f)
                )
            }
            "NW_7" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.22f),
                    size = Size(headW - w * 0.06f, headH - h * 0.24f)
                )
                // Wide horseshoe thinning leaving thin side/back band
                drawOval(
                    color = scalpColor,
                    topLeft = Offset(cx - w * 0.23f, headTop + h * 0.08f),
                    size = Size(w * 0.46f, h * 0.56f)
                )
            }
            "LW_1" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.06f),
                    size = Size(headW - w * 0.06f, headH - h * 0.08f)
                )
                // Mildly widened central part
                drawLine(
                    color = scalpColor,
                    start = Offset(cx, headTop + h * 0.12f),
                    end = Offset(cx, cy + h * 0.18f),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            "LW_2" -> {
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.06f),
                    size = Size(headW - w * 0.06f, headH - h * 0.08f)
                )
                // Noticeably wider central part
                drawOval(
                    color = scalpColor.copy(alpha = 0.88f),
                    topLeft = Offset(cx - w * 0.08f, headTop + h * 0.13f),
                    size = Size(w * 0.16f, h * 0.42f)
                )
            }
            else -> { // LW_3
                drawOval(
                    color = hairColor.copy(alpha = 0.85f),
                    topLeft = Offset(headLeft + w * 0.03f, headTop + h * 0.06f),
                    size = Size(headW - w * 0.06f, headH - h * 0.08f)
                )
                // Diffuse top/crown thinning
                drawOval(
                    color = scalpColor.copy(alpha = 0.88f),
                    topLeft = Offset(cx - w * 0.16f, headTop + h * 0.12f),
                    size = Size(w * 0.32f, h * 0.48f)
                )
            }
        }

        // Head outline
        drawOval(
            color = outlineColor,
            topLeft = Offset(headLeft, headTop),
            size = Size(headW, headH),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
