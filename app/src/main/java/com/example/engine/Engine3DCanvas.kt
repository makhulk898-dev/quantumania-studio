package com.example.engine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.NodeRole
import com.example.data.NodeShape
import com.example.ui.theme.QuantumAmber
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.QuantumMagenta
import com.example.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x,
    )
    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun normalized(): Vec3 {
        val len = sqrt(x * x + y * y + z * z).coerceAtLeast(1e-5f)
        return Vec3(x / len, y / len, z / len)
    }
}

private data class ProjectedFace(
    val points: List<Offset>,
    val depth: Float,
    val fill: Color,
    val stroke: Color,
    val strokeWidth: Float,
    val isPanelFace: Boolean = false,
)

private data class Mesh3D(
    val vertices: List<Vec3>,
    val faces: List<IntArray>,
)

private fun buildMesh(shape: NodeShape): Mesh3D = when (shape) {
    NodeShape.PYRAMID, NodeShape.TRIANGLE -> Mesh3D(
        vertices = listOf(
            Vec3(-0.5f, -0.5f, -0.5f),
            Vec3(0.5f, -0.5f, -0.5f),
            Vec3(0.5f, -0.5f, 0.5f),
            Vec3(-0.5f, -0.5f, 0.5f),
            Vec3(0f, 0.55f, 0f),
        ),
        faces = listOf(
            intArrayOf(0, 1, 2, 3),
            intArrayOf(0, 4, 1),
            intArrayOf(1, 4, 2),
            intArrayOf(2, 4, 3),
            intArrayOf(3, 4, 0),
        ),
    )
    NodeShape.DIAMOND, NodeShape.STAR -> Mesh3D(
        vertices = listOf(
            Vec3(0f, 0.65f, 0f),
            Vec3(0.52f, 0f, 0f),
            Vec3(0f, 0f, 0.52f),
            Vec3(-0.52f, 0f, 0f),
            Vec3(0f, 0f, -0.52f),
            Vec3(0f, -0.65f, 0f),
        ),
        faces = listOf(
            intArrayOf(0, 2, 1),
            intArrayOf(0, 3, 2),
            intArrayOf(0, 4, 3),
            intArrayOf(0, 1, 4),
            intArrayOf(5, 1, 2),
            intArrayOf(5, 2, 3),
            intArrayOf(5, 3, 4),
            intArrayOf(5, 4, 1),
        ),
    )
    NodeShape.SPHERE, NodeShape.CIRCLE -> buildUvSphereMesh(rings = 5, segments = 8)
    NodeShape.PRISM -> buildCylinderPrismMesh(sides = 6)
    else -> Mesh3D(
        vertices = listOf(
            Vec3(-0.5f, -0.5f, -0.5f),
            Vec3(0.5f, -0.5f, -0.5f),
            Vec3(0.5f, 0.5f, -0.5f),
            Vec3(-0.5f, 0.5f, -0.5f),
            Vec3(-0.5f, -0.5f, 0.5f),
            Vec3(0.5f, -0.5f, 0.5f),
            Vec3(0.5f, 0.5f, 0.5f),
            Vec3(-0.5f, 0.5f, 0.5f),
        ),
        faces = listOf(
            intArrayOf(4, 5, 6, 7), // front
            intArrayOf(1, 0, 3, 2), // back
            intArrayOf(0, 4, 7, 3), // left
            intArrayOf(5, 1, 2, 6), // right
            intArrayOf(7, 6, 2, 3), // top
            intArrayOf(0, 1, 5, 4), // bottom
        ),
    )
}

private fun buildCylinderPrismMesh(sides: Int): Mesh3D {
    val verts = mutableListOf<Vec3>()
    val faces = mutableListOf<IntArray>()
    for (i in 0 until sides) {
        val a = (2.0 * PI * i / sides).toFloat()
        verts.add(Vec3(cos(a) * 0.48f, -0.5f, sin(a) * 0.48f))
    }
    for (i in 0 until sides) {
        val a = (2.0 * PI * i / sides).toFloat()
        verts.add(Vec3(cos(a) * 0.48f, 0.5f, sin(a) * 0.48f))
    }
    faces.add((0 until sides).reversed().toList().toIntArray()) // bottom
    faces.add((sides until sides * 2).toList().toIntArray()) // top
    for (i in 0 until sides) {
        val next = (i + 1) % sides
        faces.add(intArrayOf(i, next, sides + next, sides + i))
    }
    return Mesh3D(verts, faces)
}

private fun buildUvSphereMesh(rings: Int, segments: Int): Mesh3D {
    val verts = mutableListOf<Vec3>()
    val faces = mutableListOf<IntArray>()
    for (r in 0..rings) {
        val phi = PI * r / rings
        val y = (cos(phi) * 0.5).toFloat()
        val ringR = (sin(phi) * 0.5).toFloat()
        for (s in 0 until segments) {
            val theta = 2.0 * PI * s / segments
            verts.add(Vec3((cos(theta) * ringR).toFloat(), y, (sin(theta) * ringR).toFloat()))
        }
    }
    for (r in 0 until rings) {
        for (s in 0 until segments) {
            val nextS = (s + 1) % segments
            val a = r * segments + s
            val b = r * segments + nextS
            val c = (r + 1) * segments + nextS
            val d = (r + 1) * segments + s
            faces.add(intArrayOf(a, d, c, b))
        }
    }
    return Mesh3D(verts, faces)
}

private fun rotateEuler(v: Vec3, rxDeg: Float, ryDeg: Float, rzDeg: Float): Vec3 {
    val rx = rxDeg * (PI / 180.0).toFloat()
    val ry = ryDeg * (PI / 180.0).toFloat()
    val rz = rzDeg * (PI / 180.0).toFloat()

    // Rotate X
    val y1 = v.y * cos(rx) - v.z * sin(rx)
    val z1 = v.y * sin(rx) + v.z * cos(rx)
    val x1 = v.x

    // Rotate Y
    val x2 = x1 * cos(ry) + z1 * sin(ry)
    val z2 = -x1 * sin(ry) + z1 * cos(ry)
    val y2 = y1

    // Rotate Z
    val x3 = x2 * cos(rz) - y2 * sin(rz)
    val y3 = x2 * sin(rz) + y2 * cos(rz)
    return Vec3(x3, y3, z2)
}

private fun worldToCamera(v: Vec3, yawDeg: Float, pitchDeg: Float, distance: Float): Vec3 {
    val yaw = yawDeg * (PI / 180.0).toFloat()
    val pitch = pitchDeg * (PI / 180.0).toFloat()

    // Orbit camera transform: yaw around Y, then pitch around X
    val cx = v.x * cos(yaw) - v.z * sin(yaw)
    val cz = v.x * sin(yaw) + v.z * cos(yaw)
    val cy = v.y * cos(pitch) - cz * sin(pitch)
    val cz2 = v.y * sin(pitch) + cz * cos(pitch)
    return Vec3(cx, cy - 0.55f, cz2 + distance)
}

@Composable
fun Engine3DCanvas(
    nodes: List<RuntimeNode>,
    selectedNodeId: String?,
    backgroundColor: Color,
    yawDeg: Float,
    pitchDeg: Float,
    cameraDistance: Float,
    wireframe: Boolean,
    showGrid: Boolean,
    isPlaying: Boolean,
    onOrbit: (deltaYaw: Float, deltaPitch: Float) -> Unit,
    onSelectNode: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hitCenters = remember { mutableStateMapOf<String, Offset>() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isPlaying) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onOrbit(dragAmount.x * 0.45f, -dragAmount.y * 0.35f)
                }
            }
            .pointerInput(nodes) {
                detectTapGestures { tapOffset ->
                    val hit = hitCenters.entries
                        .filter { (_, center) -> hypot(center.x - tapOffset.x, center.y - tapOffset.y) < 92f }
                        .minByOrNull { (_, center) -> hypot(center.x - tapOffset.x, center.y - tapOffset.y) }
                    onSelectNode(hit?.key)
                }
            },
    ) {
        drawRect(backgroundColor)

        val w = size.width
        val h = size.height
        val focal = minOf(w, h) * 0.88f
        val cx = w * 0.5f
        val cy = h * 0.53f

        fun project(cam: Vec3): Offset? {
            if (cam.z < 0.4f) return null
            val scale = focal / cam.z
            return Offset(cx + cam.x * scale, cy - cam.y * scale)
        }

        // Draw perspective floor grid
        if (showGrid) {
            val gridRange = 5
            for (i in -gridRange..gridRange) {
                val p1 = project(worldToCamera(Vec3(i.toFloat(), -0.52f, -gridRange.toFloat()), yawDeg, pitchDeg, cameraDistance))
                val p2 = project(worldToCamera(Vec3(i.toFloat(), -0.52f, gridRange.toFloat()), yawDeg, pitchDeg, cameraDistance))
                if (p1 != null && p2 != null) {
                    val alpha = if (i == 0) 0.45f else 0.16f
                    val col = if (i == 0) QuantumCyan.copy(alpha = alpha) else Color(0xFF476294).copy(alpha = alpha)
                    drawLine(col, p1, p2, strokeWidth = if (i == 0) 2.5f else 1.2f)
                }
                val q1 = project(worldToCamera(Vec3(-gridRange.toFloat(), -0.52f, i.toFloat()), yawDeg, pitchDeg, cameraDistance))
                val q2 = project(worldToCamera(Vec3(gridRange.toFloat(), -0.52f, i.toFloat()), yawDeg, pitchDeg, cameraDistance))
                if (q1 != null && q2 != null) {
                    val alpha = if (i == 0) 0.45f else 0.16f
                    val col = if (i == 0) QuantumMagenta.copy(alpha = alpha) else Color(0xFF476294).copy(alpha = alpha)
                    drawLine(col, q1, q2, strokeWidth = if (i == 0) 2.5f else 1.2f)
                }
            }
            // Y-axis gizmo at origin
            val oy0 = project(worldToCamera(Vec3(0f, -0.52f, 0f), yawDeg, pitchDeg, cameraDistance))
            val oy1 = project(worldToCamera(Vec3(0f, 1.8f, 0f), yawDeg, pitchDeg, cameraDistance))
            if (oy0 != null && oy1 != null) {
                drawLine(QuantumEmerald.copy(alpha = 0.55f), oy0, oy1, strokeWidth = 2.6f)
            }
        }

        val lightDir = Vec3(0.45f, 0.85f, -0.55f).normalized()
        val projectedFaces = mutableListOf<ProjectedFace>()
        hitCenters.clear()

        for (node in nodes) {
            if (!node.visible || node.collected) continue
            val isSelected = node.source.nodeId == selectedNodeId
            val mesh = buildMesh(node.source.shapeEnum)
            val baseColor = parseHexColor(node.colorHex, QuantumCyan)
            val sx = node.source.scaleX.toFloat()
            val sy = node.source.scaleY.toFloat()
            val sz = node.source.scaleZ.toFloat()

            // Center hit-test point
            val centerCam = worldToCamera(
                Vec3(node.x.toFloat(), node.y.toFloat(), node.z.toFloat()),
                yawDeg,
                pitchDeg,
                cameraDistance,
            )
            project(centerCam)?.let { hitCenters[node.source.nodeId] = it }

            val camVerts = mesh.vertices.map { lv ->
                val scaled = Vec3(lv.x * sx, lv.y * sy, lv.z * sz)
                val rot = rotateEuler(scaled, node.rotX.toFloat(), node.rotY.toFloat(), node.rotZ.toFloat())
                val world = Vec3(rot.x + node.x.toFloat(), rot.y + node.y.toFloat(), rot.z + node.z.toFloat())
                worldToCamera(world, yawDeg, pitchDeg, cameraDistance)
            }

            val worldVerts = mesh.vertices.map { lv ->
                val scaled = Vec3(lv.x * sx, lv.y * sy, lv.z * sz)
                val rot = rotateEuler(scaled, node.rotX.toFloat(), node.rotY.toFloat(), node.rotZ.toFloat())
                Vec3(rot.x + node.x.toFloat(), rot.y + node.y.toFloat(), rot.z + node.z.toFloat())
            }

            val isPanel = node.source.shapeEnum == NodeShape.PANEL

            for (face in mesh.faces) {
                if (face.size < 3) continue
                val cPts = face.map { camVerts[it] }
                if (cPts.any { it.z < 0.4f }) continue

                val sPts = cPts.mapNotNull { project(it) }
                if (sPts.size != face.size) continue

                val avgDepth = cPts.map { it.z }.average().toFloat()

                // World-space lighting normal
                val w0 = worldVerts[face[0]]
                val w1 = worldVerts[face[1]]
                val w2 = worldVerts[face[2]]
                val normal = (w1 - w0).cross(w2 - w0).normalized()
                val diffuse = normal.dot(lightDir).coerceIn(-1f, 1f)
                val brightness = (0.50f + 0.50f * ((diffuse + 1f) * 0.5f)).coerceIn(0.32f, 1.15f)

                val shaded = Color(
                    red = (baseColor.red * brightness).coerceIn(0f, 1f),
                    green = (baseColor.green * brightness).coerceIn(0f, 1f),
                    blue = (baseColor.blue * brightness).coerceIn(0f, 1f),
                    alpha = when {
                        wireframe -> 0.14f
                        isPanel -> 0.42f
                        else -> 0.94f
                    },
                )

                val edgeColor = when {
                    isSelected -> QuantumCyan
                    wireframe -> baseColor.copy(alpha = 0.92f)
                    isPanel -> baseColor.copy(alpha = 0.9f)
                    node.source.roleEnum == NodeRole.HAZARD -> QuantumMagenta.copy(alpha = 0.85f)
                    node.source.roleEnum == NodeRole.COLLECTIBLE -> QuantumAmber.copy(alpha = 0.7f)
                    else -> Color.White.copy(alpha = 0.16f)
                }

                projectedFaces.add(
                    ProjectedFace(
                        points = sPts,
                        depth = avgDepth,
                        fill = shaded,
                        stroke = edgeColor,
                        strokeWidth = if (isSelected) 3.4f else if (wireframe || isPanel) 2.2f else 1.1f,
                        isPanelFace = isPanel && face.size == 4 && face === mesh.faces[0],
                    )
                )
            }
        }

        // Painter's algorithm sort: back to front
        projectedFaces.sortByDescending { it.depth }

        for (pf in projectedFaces) {
            val path = Path().apply {
                moveTo(pf.points[0].x, pf.points[0].y)
                for (i in 1 until pf.points.size) {
                    lineTo(pf.points[i].x, pf.points[i].y)
                }
                close()
            }
            drawPath(path, color = pf.fill)
            drawPath(path, color = pf.stroke, style = Stroke(width = pf.strokeWidth))

            // Draw subtle holographic UI lines inside Spatial 3D Software panels
            if (pf.isPanelFace && pf.points.size == 4) {
                fun lerpPt(a: Offset, b: Offset, t: Float) =
                    Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                val bl = pf.points[0]
                val br = pf.points[1]
                val tr = pf.points[2]
                val tl = pf.points[3]
                val barYs = listOf(0.75f, 0.52f, 0.30f)
                barYs.forEachIndexed { idx, frac ->
                    val left = lerpPt(bl, tl, frac)
                    val right = lerpPt(br, tr, frac)
                    val pStart = lerpPt(left, right, 0.12f)
                    val pEnd = lerpPt(left, right, if (idx == 0) 0.62f else if (idx == 1) 0.85f else 0.45f)
                    drawLine(
                        color = if (idx == 2) QuantumAmber.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.65f),
                        start = pStart,
                        end = pEnd,
                        strokeWidth = if (idx == 2) 5f else 3f,
                    )
                }
            }
        }

        // Draw subtle corner highlight ring on selected node
        selectedNodeId?.let { id ->
            hitCenters[id]?.let { center ->
                drawCircle(
                    color = QuantumCyan.copy(alpha = 0.25f),
                    radius = 28f,
                    center = center,
                    style = Stroke(width = 2.5f),
                )
            }
        }
    }
}
