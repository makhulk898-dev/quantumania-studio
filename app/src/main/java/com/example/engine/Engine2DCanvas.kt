package com.example.engine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.NodeRole
import com.example.data.NodeShape
import com.example.ui.theme.QuantumAmber
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.QuantumMagenta
import com.example.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun Engine2DCanvas(
    nodes: List<RuntimeNode>,
    selectedNodeId: String?,
    backgroundColor: Color,
    showGrid: Boolean,
    gridSnap: Boolean,
    isPlaying: Boolean,
    onSelectNode: (String?) -> Unit,
    onMoveNode: (nodeId: String, newX: Double, newY: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draggingId by remember { mutableStateOf<String?>(null) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(nodes, isPlaying, gridSnap) {
                if (!isPlaying) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val unitPx = minOf(size.width, size.height) / 10.5f
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.5f
                            val wx = (start.x - cx) / unitPx
                            val wy = (cy - start.y) / unitPx
                            val hit = nodes.lastOrNull { n ->
                                n.visible && abs(wx - n.x) <= n.source.scaleX * 0.72 && abs(wy - n.y) <= n.source.scaleY * 0.72
                            }
                            draggingId = hit?.source?.nodeId
                            onSelectNode(draggingId)
                        },
                        onDragEnd = { draggingId = null },
                        onDragCancel = { draggingId = null },
                        onDrag = { change, dragAmount ->
                            val id = draggingId ?: return@detectDragGestures
                            change.consume()
                            val unitPx = minOf(size.width, size.height) / 10.5f
                            val current = nodes.firstOrNull { it.source.nodeId == id } ?: return@detectDragGestures
                            var nx = current.x + dragAmount.x / unitPx
                            var ny = current.y - dragAmount.y / unitPx
                            if (gridSnap) {
                                nx = (nx * 4.0).roundToInt() / 4.0
                                ny = (ny * 4.0).roundToInt() / 4.0
                            }
                            onMoveNode(id, nx.coerceIn(-6.5, 6.5), ny.coerceIn(-5.0, 5.0))
                        },
                    )
                }
            }
            .pointerInput(nodes) {
                detectTapGestures { tap ->
                    val unitPx = minOf(size.width, size.height) / 10.5f
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val wx = (tap.x - cx) / unitPx
                    val wy = (cy - tap.y) / unitPx
                    val hit = nodes.lastOrNull { n ->
                        n.visible && !n.collected &&
                            abs(wx - n.x) <= n.source.scaleX * 0.75 &&
                            abs(wy - n.y) <= n.source.scaleY * 0.75
                    }
                    onSelectNode(hit?.source?.nodeId)
                }
            },
    ) {
        drawRect(backgroundColor)

        val unitPx = minOf(size.width, size.height) / 10.5f
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        if (showGrid) {
            val cols = (size.width / unitPx).toInt() + 2
            val rows = (size.height / unitPx).toInt() + 2
            for (i in -cols..cols) {
                val x = cx + i * unitPx
                val isAxis = i == 0
                drawLine(
                    color = if (isAxis) QuantumEmerald.copy(alpha = 0.35f) else Color(0xFF3A5282).copy(alpha = 0.18f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = if (isAxis) 2.2f else 1f,
                )
            }
            for (j in -rows..rows) {
                val y = cy - j * unitPx
                val isAxis = j == 0
                drawLine(
                    color = if (isAxis) QuantumCyan.copy(alpha = 0.35f) else Color(0xFF3A5282).copy(alpha = 0.18f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = if (isAxis) 2.2f else 1f,
                )
            }
        }

        for (node in nodes) {
            if (!node.visible || node.collected) continue
            val isSelected = node.source.nodeId == selectedNodeId
            val baseColor = parseHexColor(node.colorHex, QuantumCyan)
            val sw = (node.source.scaleX * unitPx).toFloat()
            val sh = (node.source.scaleY * unitPx).toFloat()
            val px = cx + (node.x * unitPx).toFloat()
            val py = cy - (node.y * unitPx).toFloat()

            // Subtle glow behind active game actors
            if (node.source.roleEnum == NodeRole.PLAYER || node.source.roleEnum == NodeRole.COLLECTIBLE) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(baseColor.copy(alpha = 0.36f), Color.Transparent),
                        center = Offset(px, py),
                        radius = maxOf(sw, sh) * 1.1f,
                    ),
                    radius = maxOf(sw, sh) * 1.1f,
                    center = Offset(px, py),
                )
            }

            rotate(degrees = -node.rotZ.toFloat(), pivot = Offset(px, py)) {
                val left = px - sw * 0.5f
                val top = py - sh * 0.5f
                when (node.source.shapeEnum) {
                    NodeShape.CIRCLE, NodeShape.SPHERE -> {
                        drawCircle(baseColor, radius = minOf(sw, sh) * 0.5f, center = Offset(px, py))
                        drawCircle(
                            Color.White.copy(alpha = 0.3f),
                            radius = minOf(sw, sh) * 0.18f,
                            center = Offset(px - sw * 0.14f, py - sh * 0.14f),
                        )
                    }
                    NodeShape.TRIANGLE, NodeShape.PYRAMID -> {
                        val path = Path().apply {
                            moveTo(px, top)
                            lineTo(left + sw, top + sh)
                            lineTo(left, top + sh)
                            close()
                        }
                        drawPath(path, baseColor)
                        drawPath(path, Color.White.copy(alpha = 0.25f), style = Stroke(2f))
                    }
                    NodeShape.DIAMOND -> {
                        val path = Path().apply {
                            moveTo(px, top)
                            lineTo(left + sw, py)
                            lineTo(px, top + sh)
                            lineTo(left, py)
                            close()
                        }
                        drawPath(path, baseColor)
                        drawPath(path, Color.White.copy(alpha = 0.3f), style = Stroke(2f))
                    }
                    NodeShape.STAR -> {
                        val outerR = minOf(sw, sh) * 0.54f
                        val innerR = outerR * 0.45f
                        val path = Path().apply {
                            for (i in 0 until 10) {
                                val angle = (-PI / 2.0) + (i * PI / 5.0)
                                val r = if (i % 2 == 0) outerR else innerR
                                val sx = px + (cos(angle) * r).toFloat()
                                val sy = py + (sin(angle) * r).toFloat()
                                if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                            }
                            close()
                        }
                        drawPath(path, baseColor)
                        drawPath(path, Color.White.copy(alpha = 0.35f), style = Stroke(2f))
                    }
                    NodeShape.PANEL -> {
                        drawRoundRect(
                            color = baseColor.copy(alpha = 0.24f),
                            topLeft = Offset(left, top),
                            size = Size(sw, sh),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        drawRoundRect(
                            color = baseColor,
                            topLeft = Offset(left, top),
                            size = Size(sw, sh),
                            cornerRadius = CornerRadius(14f, 14f),
                            style = Stroke(width = 2.6f),
                        )
                        // Mini wireframe bar indicators inside panel
                        drawLine(Color.White.copy(0.65f), Offset(left + sw * 0.14f, top + sh * 0.32f), Offset(left + sw * 0.65f, top + sh * 0.32f), 4f)
                        drawLine(Color.White.copy(0.35f), Offset(left + sw * 0.14f, top + sh * 0.55f), Offset(left + sw * 0.84f, top + sh * 0.55f), 3f)
                        drawLine(QuantumAmber.copy(0.85f), Offset(left + sw * 0.14f, top + sh * 0.76f), Offset(left + sw * 0.48f, top + sh * 0.76f), 6f)
                    }
                    else -> {
                        val r = if (node.source.shapeEnum == NodeShape.PLATFORM) 8f else 12f
                        drawRoundRect(
                            color = baseColor,
                            topLeft = Offset(left, top),
                            size = Size(sw, sh),
                            cornerRadius = CornerRadius(r, r),
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(left, top),
                            size = Size(sw, sh),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 1.6f),
                        )
                    }
                }

                // Role badge rim indicator
                when (node.source.roleEnum) {
                    NodeRole.BOUNCE -> drawLine(QuantumEmerald, Offset(left + 4f, top + 3f), Offset(left + sw - 4f, top + 3f), 5f)
                    NodeRole.HAZARD -> drawLine(QuantumMagenta, Offset(left + 4f, top + sh - 3f), Offset(left + sw - 4f, top + sh - 3f), 4f)
                    NodeRole.COLLECTIBLE -> drawCircle(QuantumAmber.copy(alpha = 0.8f), 4f, Offset(px, py))
                    else -> {}
                }

                if (isSelected) {
                    drawRoundRect(
                        color = QuantumCyan,
                        topLeft = Offset(left - 6f, top - 6f),
                        size = Size(sw + 12f, sh + 12f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 3f),
                    )
                }
            }
        }
    }
}
