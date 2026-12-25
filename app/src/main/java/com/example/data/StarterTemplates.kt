package com.example.data

import com.example.R

data class ProjectTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val thumbnailRes: Int,
    val accentHex: String,
    val builder: () -> QuantumProject,
)

object StarterTemplates {
    val all: List<ProjectTemplate> = listOf(
        ProjectTemplate(
            id = "tpl_arena_3d",
            title = "Quantum Arena 3D",
            subtitle = "Orbitable 3D platformer with crystals & beacon",
            badge = "3D GAME",
            thumbnailRes = R.drawable.img_template_game3d,
            accentHex = "#00E5FF",
            builder = { createQuantumArena3D() },
        ),
        ProjectTemplate(
            id = "tpl_hopper_2d",
            title = "Neon Hopper 2D",
            subtitle = "Side-scroll arcade with coins & bounce pads",
            badge = "2D GAME",
            thumbnailRes = R.drawable.img_template_game2d,
            accentHex = "#FFB020",
            builder = { createNeonHopper2D() },
        ),
        ProjectTemplate(
            id = "tpl_orbit_ui",
            title = "Orbit Control UI",
            subtitle = "Interactive app dashboard with live widgets",
            badge = "2D APP",
            thumbnailRes = R.drawable.img_template_software,
            accentHex = "#10E59B",
            builder = { createOrbitControlApp() },
        ),
        ProjectTemplate(
            id = "tpl_spatial_3d",
            title = "Spatial Deck 3D",
            subtitle = "Floating 3D software panels & telemetry",
            badge = "3D APP",
            thumbnailRes = R.drawable.img_template_game3d,
            accentHex = "#9B72FF",
            builder = { createSpatialDeck3D() },
        ),
    )

    fun createQuantumArena3D(): QuantumProject = QuantumProject(
        name = "Quantum Arena 3D",
        description = "Floating 3D arena with controllable hero cube, crystals, towers, and jump logic.",
        projectType = ProjectType.GAME.name,
        dimension = Dimension.D3.name,
        accentColorHex = "#00E5FF",
        gravity = 11.0,
        bgColorHex = "#090E1B",
        nodes = listOf(
            SceneNode("p_ground", "Arena Deck", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#1E2F54", 0.0, -0.35, 0.0, scaleX = 5.4, scaleY = 0.35, scaleZ = 5.4),
            SceneNode("p_hero", "Hero Cube", NodeShape.CUBE.name, NodeRole.PLAYER.name, "#00E5FF", 0.0, 0.9, 0.6, scaleX = 0.85, scaleY = 0.85, scaleZ = 0.85, spinSpeed = 12.0),
            SceneNode("c_1", "North Crystal", NodeShape.DIAMOND.name, NodeRole.COLLECTIBLE.name, "#FFB020", 0.0, 1.4, -2.0, scaleX = 0.65, scaleY = 0.9, scaleZ = 0.65, spinSpeed = 65.0),
            SceneNode("c_2", "East Crystal", NodeShape.DIAMOND.name, NodeRole.COLLECTIBLE.name, "#FFB020", 2.1, 1.7, 0.2, scaleX = 0.6, scaleY = 0.85, scaleZ = 0.6, spinSpeed = -75.0),
            SceneNode("c_3", "West Crystal", NodeShape.DIAMOND.name, NodeRole.COLLECTIBLE.name, "#10E59B", -2.0, 1.5, -0.6, scaleX = 0.6, scaleY = 0.85, scaleZ = 0.6, spinSpeed = 80.0),
            SceneNode("t_1", "Beacon Spire", NodeShape.PYRAMID.name, NodeRole.STATIC.name, "#9B72FF", -2.3, 1.2, -2.3, scaleX = 1.0, scaleY = 2.0, scaleZ = 1.0, spinSpeed = 20.0),
            SceneNode("t_2", "Relay Pillar", NodeShape.PRISM.name, NodeRole.STATIC.name, "#3B82F6", 2.3, 1.1, -2.3, scaleX = 0.75, scaleY = 1.9, scaleZ = 0.75),
            SceneNode("h_1", "Pulse Hazard", NodeShape.SPHERE.name, NodeRole.HAZARD.name, "#FF4D7D", 1.1, 0.75, 1.9, scaleX = 0.68, scaleY = 0.68, scaleZ = 0.68, spinSpeed = 45.0),
            SceneNode("b_1", "Boost Pad", NodeShape.PLATFORM.name, NodeRole.BOUNCE.name, "#10E59B", -1.4, 0.12, 1.8, scaleX = 1.2, scaleY = 0.18, scaleZ = 1.2),
        ),
        widgets = listOf(
            UiWidget("w_hud", WidgetType.COUNTER.name, "Crystals", "Tap coins or steer hero", "#FFB020", 0.0),
            UiWidget("w_jmp", WidgetType.BUTTON.name, "Quantum Jump", "", "#00E5FF", actionType = WidgetAction.JUMP_PLAYER.name, actionMessage = "Boost engaged!"),
        ),
        rules = listOf(
            LogicRule("r_1", "Hero Tap Jump", RuleTrigger.ON_TAP.name, "p_hero", RuleAction.BOUNCE.name, "7.2", true),
            LogicRule("r_2", "Collect Bonus", RuleTrigger.ON_COLLIDE.name, "c_1", RuleAction.SHOW_TOAST.name, "Crystal synced!", true),
            LogicRule("r_3", "Victory Pulse", RuleTrigger.ON_SCORE.name, "t_1", RuleAction.COLOR_PULSE.name, "#10E59B", true),
        ),
    )

    fun createNeonHopper2D(): QuantumProject = QuantumProject(
        name = "Neon Hopper 2D",
        description = "Crisp 2D arcade level with gravity, golden coins, jump pad, and spike hazard.",
        projectType = ProjectType.GAME.name,
        dimension = Dimension.D2.name,
        accentColorHex = "#FFB020",
        gravity = 12.5,
        bgColorHex = "#080D1A",
        nodes = listOf(
            SceneNode("g_floor", "Base Deck", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#1E2F54", 0.0, -3.2, 0.0, scaleX = 7.2, scaleY = 0.65, scaleZ = 1.0),
            SceneNode("g_plat1", "Left Ledge", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#26406E", -2.3, -1.2, 0.0, scaleX = 2.4, scaleY = 0.45, scaleZ = 1.0),
            SceneNode("g_plat2", "Sky Bridge", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#26406E", 1.8, 0.2, 0.0, scaleX = 2.6, scaleY = 0.45, scaleZ = 1.0),
            SceneNode("g_player", "Runner", NodeShape.RECT.name, NodeRole.PLAYER.name, "#00E5FF", -2.4, 0.2, 0.0, scaleX = 0.9, scaleY = 0.9, scaleZ = 1.0),
            SceneNode("g_coin1", "Coin A", NodeShape.STAR.name, NodeRole.COLLECTIBLE.name, "#FFB020", -0.6, 0.4, 0.0, scaleX = 0.75, scaleY = 0.75, scaleZ = 1.0, spinSpeed = 75.0),
            SceneNode("g_coin2", "Coin B", NodeShape.STAR.name, NodeRole.COLLECTIBLE.name, "#FFB020", 1.8, 1.35, 0.0, scaleX = 0.75, scaleY = 0.75, scaleZ = 1.0, spinSpeed = -75.0),
            SceneNode("g_coin3", "Coin C", NodeShape.CIRCLE.name, NodeRole.COLLECTIBLE.name, "#10E59B", 3.0, -1.9, 0.0, scaleX = 0.7, scaleY = 0.7, scaleZ = 1.0),
            SceneNode("g_pad", "Spring Pad", NodeShape.PLATFORM.name, NodeRole.BOUNCE.name, "#10E59B", 0.1, -2.6, 0.0, scaleX = 1.35, scaleY = 0.32, scaleZ = 1.0),
            SceneNode("g_spike", "Laser Spike", NodeShape.TRIANGLE.name, NodeRole.HAZARD.name, "#FF4D7D", 2.0, -2.35, 0.0, scaleX = 0.85, scaleY = 0.85, scaleZ = 1.0),
        ),
        widgets = listOf(
            UiWidget("w_sc", WidgetType.COUNTER.name, "Score", "Collect coins & avoid spikes", "#FFB020", 0.0),
            UiWidget("w_btn", WidgetType.BUTTON.name, "Jump", "", "#00E5FF", actionType = WidgetAction.JUMP_PLAYER.name, actionMessage = "Hop!"),
        ),
        rules = listOf(
            LogicRule("r_hop", "Tap to Hop", RuleTrigger.ON_TAP.name, "g_player", RuleAction.BOUNCE.name, "8.2", true),
            LogicRule("r_pulse", "Timer Spark", RuleTrigger.ON_TIMER.name, "g_coin2", RuleAction.COLOR_PULSE.name, "#00E5FF", true),
        ),
    )

    fun createOrbitControlApp(): QuantumProject = QuantumProject(
        name = "Orbit Control UI",
        description = "Interactive dark-mode utility app with live counters, toggles, progress, and charts.",
        projectType = ProjectType.SOFTWARE.name,
        dimension = Dimension.D2.name,
        accentColorHex = "#10E59B",
        gravity = 0.0,
        bgColorHex = "#0B1120",
        nodes = listOf(
            SceneNode("s_card", "Core Module", NodeShape.PANEL.name, NodeRole.STATIC.name, "#00E5FF", 0.0, 0.4, 0.0, scaleX = 3.2, scaleY = 1.9, scaleZ = 0.3),
            SceneNode("s_node", "Sync Pulse", NodeShape.CIRCLE.name, NodeRole.COLLECTIBLE.name, "#10E59B", 0.0, -1.5, 0.0, scaleX = 0.85, scaleY = 0.85, scaleZ = 0.85, spinSpeed = 30.0),
        ),
        widgets = listOf(
            UiWidget("w_1", WidgetType.HEADER.name, "Orbit Mission Deck", "Live prototype software app", "#00E5FF", fontSize = 22),
            UiWidget("w_2", WidgetType.CARD.name, "System Status", "All telemetry pipelines running smoothly.", "#10E59B"),
            UiWidget("w_3", WidgetType.COUNTER.name, "Active Units", "Use buttons below to modify state", "#FFB020", 12.0),
            UiWidget("w_4", WidgetType.PROGRESS.name, "Build Readiness", "Linked dynamically to counter value", "#00E5FF", 68.0),
            UiWidget("w_5", WidgetType.TOGGLE.name, "Auto-Sync Mode", "Enable live background updates", "#9B72FF", valueBool = true),
            UiWidget("w_6", WidgetType.INPUT.name, "Project Note", "Type a live status message...", "#00E5FF"),
            UiWidget("w_7", WidgetType.BUTTON.name, "Add Unit (+1)", "", "#10E59B", actionType = WidgetAction.INCREMENT.name, actionMessage = "Unit added!"),
            UiWidget("w_8", WidgetType.BUTTON.name, "Reset Deck", "", "#FF4D7D", actionType = WidgetAction.RESET.name, actionMessage = "Counter cleared"),
            UiWidget("w_9", WidgetType.CHART.name, "Throughput Curve", "Simulated output metrics", "#00E5FF", 74.0),
        ),
        rules = listOf(
            LogicRule("r_app1", "Startup Toast", RuleTrigger.ON_START.name, "", RuleAction.SHOW_TOAST.name, "Orbit UI online", true),
            LogicRule("r_app2", "Pulse Timer", RuleTrigger.ON_TIMER.name, "s_node", RuleAction.SPIN.name, "90", true),
        ),
    )

    fun createSpatialDeck3D(): QuantumProject = QuantumProject(
        name = "Spatial Deck 3D",
        description = "3D spatial software layout featuring floating translucent holographic interface planes.",
        projectType = ProjectType.SOFTWARE.name,
        dimension = Dimension.D3.name,
        accentColorHex = "#9B72FF",
        gravity = 0.0,
        bgColorHex = "#090D19",
        nodes = listOf(
            SceneNode("sp_main", "Main Display", NodeShape.PANEL.name, NodeRole.STATIC.name, "#00E5FF", 0.0, 1.35, -0.8, rotX = -6.0, scaleX = 3.2, scaleY = 1.9, scaleZ = 0.16),
            SceneNode("sp_left", "Metrics Wing", NodeShape.PANEL.name, NodeRole.STATIC.name, "#9B72FF", -2.7, 1.15, 0.4, rotY = 28.0, scaleX = 1.9, scaleY = 1.45, scaleZ = 0.14),
            SceneNode("sp_right", "Action Wing", NodeShape.PANEL.name, NodeRole.STATIC.name, "#FFB020", 2.7, 1.15, 0.4, rotY = -28.0, scaleX = 1.9, scaleY = 1.45, scaleZ = 0.14),
            SceneNode("sp_orb", "Quantum Core", NodeShape.DIAMOND.name, NodeRole.COLLECTIBLE.name, "#10E59B", 0.0, 0.35, 1.4, scaleX = 0.55, scaleY = 0.72, scaleZ = 0.55, spinSpeed = 70.0),
            SceneNode("sp_base", "Floor Grid Pad", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#182442", 0.0, -0.35, 0.0, scaleX = 6.0, scaleY = 0.18, scaleZ = 4.2),
        ),
        widgets = listOf(
            UiWidget("sw_1", WidgetType.HEADER.name, "Spatial Workspace", "3D interface prototype", "#9B72FF", fontSize = 20),
            UiWidget("sw_2", WidgetType.COUNTER.name, "Active Panels", "Live spatial HUD count", "#00E5FF", 3.0),
            UiWidget("sw_3", WidgetType.PROGRESS.name, "Render Budget", "Target 60 FPS", "#10E59B", 82.0),
            UiWidget("sw_4", WidgetType.BUTTON.name, "Pulse 3D Panels", "", "#9B72FF", actionType = WidgetAction.SPIN_ALL.name, actionMessage = "Panels pulsing!"),
        ),
        rules = listOf(
            LogicRule("r_sp1", "Orb Rotate", RuleTrigger.ON_TIMER.name, "sp_orb", RuleAction.COLOR_PULSE.name, "#FFB020", true),
        ),
    )

    fun createBlank(
        name: String,
        description: String,
        type: ProjectType,
        dimension: Dimension,
        accentHex: String,
        targetPlatform: TargetPlatform = TargetPlatform.CROSS_PLATFORM,
    ): QuantumProject {
        val nodes = if (type == ProjectType.GAME) {
            if (dimension == Dimension.D3) {
                listOf(
                    SceneNode("b_floor", "Floor", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#1E2F54", 0.0, -0.35, 0.0, scaleX = 4.8, scaleY = 0.3, scaleZ = 4.8),
                    SceneNode("b_hero", "Hero", NodeShape.CUBE.name, NodeRole.PLAYER.name, accentHex, 0.0, 0.9, 0.0, scaleX = 0.9, scaleY = 0.9, scaleZ = 0.9),
                )
            } else {
                listOf(
                    SceneNode("b_floor", "Ground", NodeShape.PLATFORM.name, NodeRole.STATIC.name, "#1E2F54", 0.0, -2.8, 0.0, scaleX = 6.5, scaleY = 0.55, scaleZ = 1.0),
                    SceneNode("b_hero", "Player", NodeShape.RECT.name, NodeRole.PLAYER.name, accentHex, 0.0, 0.0, 0.0, scaleX = 0.9, scaleY = 0.9, scaleZ = 1.0),
                )
            }
        } else {
            listOf(
                SceneNode("b_panel", "App Panel", NodeShape.PANEL.name, NodeRole.STATIC.name, accentHex, 0.0, 0.8, 0.0, scaleX = 2.8, scaleY = 1.7, scaleZ = 0.16),
            )
        }

        val widgets = if (type == ProjectType.SOFTWARE) {
            listOf(
                UiWidget("bw_1", WidgetType.HEADER.name, name.ifBlank { "My App" }, description.ifBlank { "Tap Edit to customize" }, accentHex, fontSize = 22),
                UiWidget("bw_2", WidgetType.COUNTER.name, "Counter", "Tap button to increment", accentHex, 0.0),
                UiWidget("bw_3", WidgetType.BUTTON.name, "Increment +1", "", accentHex, actionType = WidgetAction.INCREMENT.name, actionMessage = "Incremented!"),
            )
        } else {
            emptyList()
        }

        return QuantumProject(
            name = name.trim().ifBlank { "Untitled ${dimension.badge} ${type.label}" },
            description = description.trim(),
            projectType = type.name,
            dimension = dimension.name,
            targetPlatform = targetPlatform.name,
            accentColorHex = accentHex,
            gravity = if (type == ProjectType.GAME) 10.5 else 0.0,
            bgColorHex = "#090E1B",
            nodes = nodes,
            widgets = widgets,
            rules = emptyList(),
        )
    }
}
