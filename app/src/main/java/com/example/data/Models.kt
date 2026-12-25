package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.UUID

enum class ProjectType(val label: String) {
    GAME("Game"),
    SOFTWARE("Software"),
}

enum class Dimension(val label: String, val badge: String) {
    D2("2D Studio", "2D"),
    D3("3D Engine", "3D"),
}

enum class TargetPlatform(val label: String, val badge: String) {
    ANDROID("Android", "ANDROID"),
    WINDOWS("Windows PC", "PC"),
    LINUX("Linux", "LINUX"),
    MACOS("macOS", "MAC"),
    WEB("Web HTML5", "WEB"),
    CROSS_PLATFORM("All Platforms", "ALL"),
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Creator",
    val email: String = "",
    val photoUrl: String? = null,
    val projectCount: Long = 0L,
    val preferredPlatform: String = TargetPlatform.CROSS_PLATFORM.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val lastSeenAt: Timestamp? = null,
) {
    val platformEnum: TargetPlatform
        get() = safeEnum(preferredPlatform, TargetPlatform.CROSS_PLATFORM)

    companion object {
        fun fromDocument(doc: DocumentSnapshot): UserProfile? {
            val data = doc.data ?: return null
            return UserProfile(
                id = doc.id,
                userId = (data["userId"] as? String) ?: doc.id,
                displayName = (data["displayName"] as? String)?.ifBlank { null } ?: "Creator",
                email = (data["email"] as? String) ?: "",
                photoUrl = data["photoUrl"] as? String,
                projectCount = (data["projectCount"] as? Number)?.toLong() ?: 0L,
                preferredPlatform = (data["preferredPlatform"] as? String) ?: TargetPlatform.CROSS_PLATFORM.name,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                lastSeenAt = doc.getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            )
        }
    }
}

enum class NodeShape(val label: String) {
    CUBE("Cube"),
    PYRAMID("Pyramid"),
    PRISM("Tower"),
    DIAMOND("Crystal"),
    SPHERE("Orb"),
    PLATFORM("Platform"),
    PANEL("UI Panel"),
    CIRCLE("Circle"),
    RECT("Block"),
    TRIANGLE("Triangle"),
    STAR("Star"),
}

enum class NodeRole(val label: String) {
    STATIC("Static"),
    PLAYER("Player"),
    COLLECTIBLE("Coin"),
    HAZARD("Hazard"),
    BOUNCE("Jump Pad"),
    DYNAMIC("Physics"),
}

enum class WidgetType(val label: String) {
    HEADER("Header"),
    TEXT("Text"),
    BUTTON("Button"),
    INPUT("Text Field"),
    COUNTER("Counter"),
    PROGRESS("Progress"),
    TOGGLE("Toggle"),
    CARD("Info Card"),
    CHART("Mini Chart"),
    SPACER("Spacer"),
}

enum class WidgetAction(val label: String) {
    NONE("No Action"),
    INCREMENT("Counter +1"),
    DECREMENT("Counter -1"),
    RESET("Reset Counter"),
    TOGGLE_STATE("Flip Toggle"),
    SHOW_MESSAGE("Show Toast"),
    JUMP_PLAYER("Jump Player"),
    SPIN_ALL("Pulse Scene"),
}

enum class RuleTrigger(val label: String) {
    ON_START("On Start"),
    ON_TAP("On Tap"),
    ON_TIMER("Every 2s"),
    ON_COLLIDE("On Collect"),
    ON_SCORE("Score ≥ 3"),
}

enum class RuleAction(val label: String) {
    BOUNCE("Bounce Up"),
    SPIN("Spin Object"),
    COLOR_PULSE("Shift Color"),
    ADD_SCORE("Score +1"),
    SUB_SCORE("Score -1"),
    SHOW_TOAST("Show Alert"),
    TOGGLE_VISIBILITY("Toggle Show"),
    RESET_SCENE("Reset Scene"),
}

inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

@Keep
@IgnoreExtraProperties
data class SceneNode(
    val nodeId: String = "n_${UUID.randomUUID().toString().take(8)}",
    val label: String = "Object",
    val shape: String = NodeShape.CUBE.name,
    val role: String = NodeRole.STATIC.name,
    val colorHex: String = "#00E5FF",
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val rotX: Double = 0.0,
    val rotY: Double = 0.0,
    val rotZ: Double = 0.0,
    val scaleX: Double = 1.0,
    val scaleY: Double = 1.0,
    val scaleZ: Double = 1.0,
    val visible: Boolean = true,
    val spinSpeed: Double = 0.0,
) {
    val shapeEnum: NodeShape get() = safeEnum(shape, NodeShape.CUBE)
    val roleEnum: NodeRole get() = safeEnum(role, NodeRole.STATIC)

    fun toMap(): Map<String, Any> = mapOf(
        "nodeId" to nodeId,
        "label" to label.take(40),
        "shape" to shapeEnum.name,
        "role" to roleEnum.name,
        "colorHex" to colorHex.ifBlank { "#00E5FF" },
        "x" to x.coerceIn(-20.0, 20.0),
        "y" to y.coerceIn(-20.0, 20.0),
        "z" to z.coerceIn(-20.0, 20.0),
        "rotX" to rotX,
        "rotY" to rotY,
        "rotZ" to rotZ,
        "scaleX" to scaleX.coerceIn(0.2, 8.0),
        "scaleY" to scaleY.coerceIn(0.2, 8.0),
        "scaleZ" to scaleZ.coerceIn(0.2, 8.0),
        "visible" to visible,
        "spinSpeed" to spinSpeed.coerceIn(-180.0, 180.0),
    )

    companion object {
        fun fromMap(map: Map<*, *>): SceneNode = SceneNode(
            nodeId = (map["nodeId"] as? String)?.ifBlank { null } ?: "n_${UUID.randomUUID().toString().take(8)}",
            label = (map["label"] as? String) ?: "Object",
            shape = (map["shape"] as? String) ?: NodeShape.CUBE.name,
            role = (map["role"] as? String) ?: NodeRole.STATIC.name,
            colorHex = (map["colorHex"] as? String) ?: "#00E5FF",
            x = (map["x"] as? Number)?.toDouble() ?: 0.0,
            y = (map["y"] as? Number)?.toDouble() ?: 0.0,
            z = (map["z"] as? Number)?.toDouble() ?: 0.0,
            rotX = (map["rotX"] as? Number)?.toDouble() ?: 0.0,
            rotY = (map["rotY"] as? Number)?.toDouble() ?: 0.0,
            rotZ = (map["rotZ"] as? Number)?.toDouble() ?: 0.0,
            scaleX = (map["scaleX"] as? Number)?.toDouble() ?: 1.0,
            scaleY = (map["scaleY"] as? Number)?.toDouble() ?: 1.0,
            scaleZ = (map["scaleZ"] as? Number)?.toDouble() ?: 1.0,
            visible = (map["visible"] as? Boolean) ?: true,
            spinSpeed = (map["spinSpeed"] as? Number)?.toDouble() ?: 0.0,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class UiWidget(
    val widgetId: String = "w_${UUID.randomUUID().toString().take(8)}",
    val widgetType: String = WidgetType.BUTTON.name,
    val label: String = "Action",
    val subtitle: String = "",
    val accentHex: String = "#FFB020",
    val valueNumber: Double = 60.0,
    val valueBool: Boolean = true,
    val actionType: String = WidgetAction.INCREMENT.name,
    val actionMessage: String = "Triggered!",
    val fontSize: Int = 16,
    val fullWidth: Boolean = true,
) {
    val typeEnum: WidgetType get() = safeEnum(widgetType, WidgetType.BUTTON)
    val actionEnum: WidgetAction get() = safeEnum(actionType, WidgetAction.NONE)

    fun toMap(): Map<String, Any> = mapOf(
        "widgetId" to widgetId,
        "widgetType" to typeEnum.name,
        "label" to label.take(60),
        "subtitle" to subtitle.take(120),
        "accentHex" to accentHex.ifBlank { "#FFB020" },
        "valueNumber" to valueNumber.coerceIn(0.0, 100.0),
        "valueBool" to valueBool,
        "actionType" to actionEnum.name,
        "actionMessage" to actionMessage.take(80),
        "fontSize" to fontSize.coerceIn(11, 36),
        "fullWidth" to fullWidth,
    )

    companion object {
        fun fromMap(map: Map<*, *>): UiWidget = UiWidget(
            widgetId = (map["widgetId"] as? String)?.ifBlank { null } ?: "w_${UUID.randomUUID().toString().take(8)}",
            widgetType = (map["widgetType"] as? String) ?: WidgetType.BUTTON.name,
            label = (map["label"] as? String) ?: "Widget",
            subtitle = (map["subtitle"] as? String) ?: "",
            accentHex = (map["accentHex"] as? String) ?: "#FFB020",
            valueNumber = (map["valueNumber"] as? Number)?.toDouble() ?: 60.0,
            valueBool = (map["valueBool"] as? Boolean) ?: true,
            actionType = (map["actionType"] as? String) ?: WidgetAction.NONE.name,
            actionMessage = (map["actionMessage"] as? String) ?: "Triggered!",
            fontSize = (map["fontSize"] as? Number)?.toInt() ?: 16,
            fullWidth = (map["fullWidth"] as? Boolean) ?: true,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class LogicRule(
    val ruleId: String = "r_${UUID.randomUUID().toString().take(8)}",
    val name: String = "New Rule",
    val trigger: String = RuleTrigger.ON_TAP.name,
    val targetNodeId: String = "",
    val action: String = RuleAction.BOUNCE.name,
    val paramValue: String = "6.5",
    val enabled: Boolean = true,
) {
    val triggerEnum: RuleTrigger get() = safeEnum(trigger, RuleTrigger.ON_TAP)
    val actionEnum: RuleAction get() = safeEnum(action, RuleAction.BOUNCE)

    fun toMap(): Map<String, Any> = mapOf(
        "ruleId" to ruleId,
        "name" to name.take(48),
        "trigger" to triggerEnum.name,
        "targetNodeId" to targetNodeId,
        "action" to actionEnum.name,
        "paramValue" to paramValue.take(64),
        "enabled" to enabled,
    )

    companion object {
        fun fromMap(map: Map<*, *>): LogicRule = LogicRule(
            ruleId = (map["ruleId"] as? String)?.ifBlank { null } ?: "r_${UUID.randomUUID().toString().take(8)}",
            name = (map["name"] as? String) ?: "Rule",
            trigger = (map["trigger"] as? String) ?: RuleTrigger.ON_TAP.name,
            targetNodeId = (map["targetNodeId"] as? String) ?: "",
            action = (map["action"] as? String) ?: RuleAction.BOUNCE.name,
            paramValue = (map["paramValue"] as? String) ?: "6.5",
            enabled = (map["enabled"] as? Boolean) ?: true,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class QuantumProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Untitled Project",
    val description: String = "",
    val projectType: String = ProjectType.GAME.name,
    val dimension: String = Dimension.D3.name,
    val targetPlatform: String = TargetPlatform.CROSS_PLATFORM.name,
    val accentColorHex: String = "#00E5FF",
    val gravity: Double = 9.8,
    val bgColorHex: String = "#0B0F1A",
    val nodes: List<SceneNode> = emptyList(),
    val widgets: List<UiWidget> = emptyList(),
    val rules: List<LogicRule> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val typeEnum: ProjectType get() = safeEnum(projectType, ProjectType.GAME)
    val dimensionEnum: Dimension get() = safeEnum(dimension, Dimension.D3)
    val platformEnum: TargetPlatform get() = safeEnum(targetPlatform, TargetPlatform.CROSS_PLATFORM)

    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "name" to name.trim().ifBlank { "Untitled" }.take(60),
        "description" to description.trim().take(240),
        "projectType" to typeEnum.name,
        "dimension" to dimensionEnum.name,
        "targetPlatform" to platformEnum.name,
        "accentColorHex" to accentColorHex.ifBlank { "#00E5FF" },
        "gravity" to gravity.coerceIn(-30.0, 30.0),
        "bgColorHex" to bgColorHex.ifBlank { "#0B0F1A" },
        "nodes" to nodes.take(MAX_NODES).map { it.toMap() },
        "widgets" to widgets.take(MAX_WIDGETS).map { it.toMap() },
        "rules" to rules.take(MAX_RULES).map { it.toMap() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "name" to name.trim().ifBlank { "Untitled" }.take(60),
        "description" to description.trim().take(240),
        "projectType" to typeEnum.name,
        "dimension" to dimensionEnum.name,
        "targetPlatform" to platformEnum.name,
        "accentColorHex" to accentColorHex.ifBlank { "#00E5FF" },
        "gravity" to gravity.coerceIn(-30.0, 30.0),
        "bgColorHex" to bgColorHex.ifBlank { "#0B0F1A" },
        "nodes" to nodes.take(MAX_NODES).map { it.toMap() },
        "widgets" to widgets.take(MAX_WIDGETS).map { it.toMap() },
        "rules" to rules.take(MAX_RULES).map { it.toMap() },
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun toShareableSpec(): String = buildString {
        appendLine("{")
        appendLine("  \"app\": \"Quantumania\",")
        appendLine("  \"boss\": \"${PlatformExporter.BOSS_NAME}\",")
        appendLine("  \"contact\": \"${PlatformExporter.BOSS_EMAIL}\",")
        appendLine("  \"name\": \"${name.replace("\"", "'")}\",")
        appendLine("  \"type\": \"${typeEnum.name}\",")
        appendLine("  \"dimension\": \"${dimensionEnum.badge}\",")
        appendLine("  \"targetPlatform\": \"${platformEnum.name}\",")
        appendLine("  \"gravity\": $gravity,")
        appendLine("  \"accent\": \"$accentColorHex\",")
        appendLine("  \"nodesCount\": ${nodes.size},")
        appendLine("  \"widgetsCount\": ${widgets.size},")
        appendLine("  \"rulesCount\": ${rules.size}")
        append("}")
    }

    companion object {
        const val MAX_NODES = 80
        const val MAX_WIDGETS = 50
        const val MAX_RULES = 40

        fun fromDocument(doc: DocumentSnapshot): QuantumProject? {
            val data = doc.data ?: return null
            val rawNodes = data["nodes"] as? List<*> ?: emptyList<Any>()
            val rawWidgets = data["widgets"] as? List<*> ?: emptyList<Any>()
            val rawRules = data["rules"] as? List<*> ?: emptyList<Any>()
            return QuantumProject(
                id = doc.id,
                userId = (data["userId"] as? String) ?: "",
                name = (data["name"] as? String) ?: "Untitled Project",
                description = (data["description"] as? String) ?: "",
                projectType = (data["projectType"] as? String) ?: ProjectType.GAME.name,
                dimension = (data["dimension"] as? String) ?: Dimension.D3.name,
                targetPlatform = (data["targetPlatform"] as? String) ?: TargetPlatform.CROSS_PLATFORM.name,
                accentColorHex = (data["accentColorHex"] as? String) ?: "#00E5FF",
                gravity = (data["gravity"] as? Number)?.toDouble() ?: 9.8,
                bgColorHex = (data["bgColorHex"] as? String) ?: "#0B0F1A",
                nodes = rawNodes.mapNotNull { (it as? Map<*, *>)?.let(SceneNode::fromMap) },
                widgets = rawWidgets.mapNotNull { (it as? Map<*, *>)?.let(UiWidget::fromMap) },
                rules = rawRules.mapNotNull { (it as? Map<*, *>)?.let(LogicRule::fromMap) },
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            )
        }
    }
}
