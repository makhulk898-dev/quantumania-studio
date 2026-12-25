package com.example.engine

import com.example.data.Dimension
import com.example.data.LogicRule
import com.example.data.NodeRole
import com.example.data.QuantumProject
import com.example.data.RuleAction
import com.example.data.RuleTrigger
import com.example.data.SceneNode
import com.example.data.WidgetAction
import kotlin.math.abs
import kotlin.math.sin

data class RuntimeNode(
    val source: SceneNode,
    val x: Double = source.x,
    val y: Double = source.y,
    val z: Double = source.z,
    val vx: Double = 0.0,
    val vy: Double = 0.0,
    val vz: Double = 0.0,
    val rotX: Double = source.rotX,
    val rotY: Double = source.rotY,
    val rotZ: Double = source.rotZ,
    val colorHex: String = source.colorHex,
    val visible: Boolean = source.visible,
    val collected: Boolean = false,
    val grounded: Boolean = false,
    val extraSpin: Double = 0.0,
) {
    fun toSceneNode(): SceneNode = source.copy(
        x = x,
        y = y,
        z = z,
        rotX = rotX,
        rotY = rotY,
        rotZ = rotZ,
        colorHex = colorHex,
        visible = visible,
    )
}

data class RuntimeState(
    val isPlaying: Boolean = false,
    val nodes: List<RuntimeNode> = emptyList(),
    val score: Int = 0,
    val appCounter: Int = 0,
    val appProgress: Float = 0.65f,
    val appToggle: Boolean = true,
    val appInputText: String = "",
    val toastMessage: String? = null,
    val toastTick: Long = 0L,
    val elapsedSec: Float = 0f,
    val lastTimerSec: Float = 0f,
    val scoreRuleFired: Boolean = false,
    val moveX: Float = 0f,
    val moveZ: Float = 0f,
) {
    companion object {
        fun fromProject(project: QuantumProject, isPlaying: Boolean = false): RuntimeState {
            val initialCounter = project.widgets.firstOrNull { it.widgetType == "COUNTER" }?.valueNumber?.toInt() ?: 0
            val initialProgress = ((project.widgets.firstOrNull { it.widgetType == "PROGRESS" }?.valueNumber ?: 65.0) / 100.0)
                .toFloat().coerceIn(0f, 1f)
            val initialToggle = project.widgets.firstOrNull { it.widgetType == "TOGGLE" }?.valueBool ?: true
            return RuntimeState(
                isPlaying = isPlaying,
                nodes = project.nodes.map { RuntimeNode(it) },
                appCounter = initialCounter,
                appProgress = initialProgress,
                appToggle = initialToggle,
            )
        }
    }
}

object SimulationEngine {
    private val pulseColors = listOf("#00E5FF", "#FFB020", "#10E59B", "#FF4D7D", "#9B72FF")

    fun startSimulation(project: QuantumProject): RuntimeState {
        var state = RuntimeState.fromProject(project, isPlaying = true)
        project.rules.filter { it.enabled && it.triggerEnum == RuleTrigger.ON_START }.forEach { rule ->
            state = applyRule(state, rule, project)
        }
        return state
    }

    fun step(state: RuntimeState, project: QuantumProject, dtRaw: Float): RuntimeState {
        if (!state.isPlaying) return state
        val dt = dtRaw.coerceIn(0.001f, 0.05f).toDouble()
        val is3D = project.dimensionEnum == Dimension.D3
        val gravity = project.gravity
        val nextElapsed = state.elapsedSec + dt.toFloat()

        val staticPlatforms = state.nodes.filter {
            it.visible && (it.source.roleEnum == NodeRole.STATIC || it.source.roleEnum == NodeRole.BOUNCE)
        }

        var score = state.score
        var toast = state.toastMessage
        var toastTick = state.toastTick
        var triggerCollideFor: String? = null
        var hitHazard = false

        val updatedNodes = state.nodes.map { node ->
            if (!node.visible || node.collected) return@map node
            val role = node.source.roleEnum

            var x = node.x
            var y = node.y
            var z = node.z
            var vx = node.vx
            var vy = node.vy
            var vz = node.vz
            var rotY = node.rotY + (node.source.spinSpeed + node.extraSpin) * dt
            var rotZ = node.rotZ + (if (!is3D) (node.source.spinSpeed + node.extraSpin) * dt else 0.0)
            var extraSpin = (node.extraSpin * (1.0 - dt * 1.6)).coerceAtLeast(0.0)
            var grounded = false

            if (role == NodeRole.COLLECTIBLE) {
                y = node.source.y + sin(nextElapsed * 3.0 + node.source.x) * 0.16
                return@map node.copy(y = y, rotY = rotY, rotZ = rotZ, extraSpin = extraSpin)
            }

            if (role == NodeRole.PLAYER) {
                val moveSpeed = 3.8
                vx = state.moveX * moveSpeed
                vz = if (is3D) state.moveZ * moveSpeed else 0.0
                vy -= gravity * dt
                x = (x + vx * dt).coerceIn(-4.2, 4.2)
                z = if (is3D) (z + vz * dt).coerceIn(-4.2, 4.2) else 0.0
                y += vy * dt

                // Collision with platforms
                for (plat in staticPlatforms) {
                    val halfW = plat.source.scaleX * 0.5 + node.source.scaleX * 0.35
                    val halfD = plat.source.scaleZ * 0.5 + node.source.scaleZ * 0.35
                    val platTop = plat.y + plat.source.scaleY * 0.5
                    val nodeBottom = y - node.source.scaleY * 0.5
                    val inX = abs(x - plat.x) <= halfW
                    val inZ = !is3D || abs(z - plat.z) <= halfD
                    if (inX && inZ && vy <= 0.0 && nodeBottom <= platTop && nodeBottom >= platTop - 0.8) {
                        y = platTop + node.source.scaleY * 0.5
                        if (plat.source.roleEnum == NodeRole.BOUNCE) {
                            vy = 8.4
                            toast = "Bounce!"
                            toastTick++
                        } else {
                            vy = 0.0
                            grounded = true
                        }
                    }
                }

                // World floor safety
                val minFloor = if (is3D) 0.35 else -3.6
                if (y < minFloor) {
                    y = minFloor
                    vy = 0.0
                    grounded = true
                }
            } else if (role == NodeRole.DYNAMIC) {
                vy -= gravity * dt
                y += vy * dt
                val minFloor = if (is3D) 0.4 else -3.2
                if (y < minFloor) {
                    y = minFloor
                    vy = -vy * 0.55
                }
            }

            node.copy(
                x = x,
                y = y,
                z = z,
                vx = vx,
                vy = vy,
                vz = vz,
                rotY = rotY,
                rotZ = rotZ,
                grounded = grounded,
                extraSpin = extraSpin,
            )
        }.toMutableList()

        // Player vs Collectibles & Hazards
        val player = updatedNodes.firstOrNull { it.source.roleEnum == NodeRole.PLAYER }
        if (player != null) {
            for (i in updatedNodes.indices) {
                val other = updatedNodes[i]
                if (other.collected || !other.visible) continue
                val distSq = (player.x - other.x) * (player.x - other.x) +
                    (player.y - other.y) * (player.y - other.y) +
                    (if (is3D) (player.z - other.z) * (player.z - other.z) else 0.0)
                if (other.source.roleEnum == NodeRole.COLLECTIBLE && distSq < 0.95) {
                    updatedNodes[i] = other.copy(collected = true, visible = false)
                    score += 1
                    triggerCollideFor = other.source.nodeId
                    toast = "Collected ${other.source.label}! +1"
                    toastTick++
                } else if (other.source.roleEnum == NodeRole.HAZARD && distSq < 0.72) {
                    hitHazard = true
                }
            }
        }

        if (hitHazard) {
            val resetNodes = updatedNodes.map { n ->
                if (n.source.roleEnum == NodeRole.PLAYER) {
                    n.copy(x = n.source.x, y = n.source.y, z = n.source.z, vx = 0.0, vy = 0.0, vz = 0.0)
                } else {
                    n
                }
            }
            return state.copy(
                nodes = resetNodes,
                score = maxOf(0, score - 1),
                elapsedSec = nextElapsed,
                toastMessage = "Hazard hit! Respawned",
                toastTick = toastTick + 1,
            )
        }

        var nextState = state.copy(
            nodes = updatedNodes,
            score = score,
            elapsedSec = nextElapsed,
            toastMessage = toast,
            toastTick = toastTick,
        )

        if (triggerCollideFor != null) {
            project.rules.filter { it.enabled && it.triggerEnum == RuleTrigger.ON_COLLIDE }.forEach { rule ->
                nextState = applyRule(nextState, rule, project)
            }
        }

        if (nextElapsed - nextState.lastTimerSec >= 2.0f) {
            nextState = nextState.copy(lastTimerSec = nextElapsed)
            project.rules.filter { it.enabled && it.triggerEnum == RuleTrigger.ON_TIMER }.forEach { rule ->
                nextState = applyRule(nextState, rule, project)
            }
        }

        if (!nextState.scoreRuleFired && nextState.score >= 3) {
            nextState = nextState.copy(scoreRuleFired = true)
            project.rules.filter { it.enabled && it.triggerEnum == RuleTrigger.ON_SCORE }.forEach { rule ->
                nextState = applyRule(nextState, rule, project)
            }
        }

        return nextState
    }

    fun jumpPlayer(state: RuntimeState): RuntimeState {
        val nodes = state.nodes.map { n ->
            if (n.source.roleEnum == NodeRole.PLAYER) {
                n.copy(vy = 6.8, grounded = false)
            } else n
        }
        return state.copy(nodes = nodes)
    }

    fun tapNode(state: RuntimeState, nodeId: String, project: QuantumProject): RuntimeState {
        var next = state
        val matchingRules = project.rules.filter {
            it.enabled && it.triggerEnum == RuleTrigger.ON_TAP &&
                (it.targetNodeId.isBlank() || it.targetNodeId == nodeId)
        }
        if (matchingRules.isNotEmpty()) {
            matchingRules.forEach { rule ->
                next = applyRule(next, rule, project)
            }
        } else {
            // Friendly tactile feedback if user taps the player node even without a rule
            val node = next.nodes.firstOrNull { it.source.nodeId == nodeId }
            if (node?.source?.roleEnum == NodeRole.PLAYER) {
                next = jumpPlayer(next)
            } else if (node != null) {
                val nodes = next.nodes.map {
                    if (it.source.nodeId == nodeId) it.copy(extraSpin = 180.0) else it
                }
                next = next.copy(nodes = nodes)
            }
        }
        return next
    }

    fun applyWidgetAction(
        state: RuntimeState,
        action: WidgetAction,
        message: String,
    ): RuntimeState = when (action) {
        WidgetAction.NONE -> state
        WidgetAction.INCREMENT -> {
            val nextCount = state.appCounter + 1
            state.copy(
                appCounter = nextCount,
                appProgress = ((nextCount % 20) / 20f).coerceIn(0.05f, 1f),
                toastMessage = message.ifBlank { "Counter: $nextCount" },
                toastTick = state.toastTick + 1,
            )
        }
        WidgetAction.DECREMENT -> {
            val nextCount = maxOf(0, state.appCounter - 1)
            state.copy(
                appCounter = nextCount,
                appProgress = ((nextCount % 20) / 20f).coerceIn(0f, 1f),
                toastMessage = message.ifBlank { "Counter: $nextCount" },
                toastTick = state.toastTick + 1,
            )
        }
        WidgetAction.RESET -> state.copy(
            appCounter = 0,
            appProgress = 0f,
            toastMessage = message.ifBlank { "Reset complete" },
            toastTick = state.toastTick + 1,
        )
        WidgetAction.TOGGLE_STATE -> state.copy(
            appToggle = !state.appToggle,
            toastMessage = if (!state.appToggle) "Enabled" else "Paused",
            toastTick = state.toastTick + 1,
        )
        WidgetAction.SHOW_MESSAGE -> state.copy(
            toastMessage = message.ifBlank { "Action fired!" },
            toastTick = state.toastTick + 1,
        )
        WidgetAction.JUMP_PLAYER -> jumpPlayer(state).copy(
            toastMessage = message.ifBlank { "Jump!" },
            toastTick = state.toastTick + 1,
        )
        WidgetAction.SPIN_ALL -> state.copy(
            nodes = state.nodes.map { it.copy(extraSpin = 220.0) },
            toastMessage = message.ifBlank { "Scene pulsed!" },
            toastTick = state.toastTick + 1,
        )
    }

    fun applyRule(state: RuntimeState, rule: LogicRule, project: QuantumProject): RuntimeState {
        val targetId = rule.targetNodeId
        return when (rule.actionEnum) {
            RuleAction.BOUNCE -> {
                val power = rule.paramValue.toDoubleOrNull()?.coerceIn(2.0, 15.0) ?: 7.0
                state.copy(
                    nodes = state.nodes.map { n ->
                        if (targetId.isBlank() && n.source.roleEnum == NodeRole.PLAYER || n.source.nodeId == targetId) {
                            n.copy(vy = power, grounded = false)
                        } else n
                    }
                )
            }
            RuleAction.SPIN -> {
                val spin = rule.paramValue.toDoubleOrNull()?.coerceIn(20.0, 360.0) ?: 160.0
                state.copy(
                    nodes = state.nodes.map { n ->
                        if (targetId.isBlank() || n.source.nodeId == targetId) n.copy(extraSpin = spin) else n
                    }
                )
            }
            RuleAction.COLOR_PULSE -> {
                val nextColor = if (rule.paramValue.startsWith("#")) {
                    val idx = (state.elapsedSec.toInt() + state.score) % pulseColors.size
                    if (idx % 2 == 0) rule.paramValue else pulseColors[idx]
                } else {
                    pulseColors[(state.elapsedSec.toInt() + 1) % pulseColors.size]
                }
                state.copy(
                    nodes = state.nodes.map { n ->
                        if (targetId.isBlank() || n.source.nodeId == targetId) n.copy(colorHex = nextColor) else n
                    }
                )
            }
            RuleAction.ADD_SCORE -> state.copy(score = state.score + (rule.paramValue.toIntOrNull() ?: 1))
            RuleAction.SUB_SCORE -> state.copy(score = maxOf(0, state.score - (rule.paramValue.toIntOrNull() ?: 1)))
            RuleAction.SHOW_TOAST -> state.copy(
                toastMessage = rule.paramValue.ifBlank { "${rule.name} fired!" },
                toastTick = state.toastTick + 1,
            )
            RuleAction.TOGGLE_VISIBILITY -> state.copy(
                nodes = state.nodes.map { n ->
                    if (n.source.nodeId == targetId) n.copy(visible = !n.visible) else n
                }
            )
            RuleAction.RESET_SCENE -> RuntimeState.fromProject(project, isPlaying = state.isPlaying).copy(
                toastMessage = "Scene reset",
                toastTick = state.toastTick + 1,
            )
        }
    }
}
