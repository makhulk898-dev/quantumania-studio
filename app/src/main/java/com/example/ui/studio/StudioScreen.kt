package com.example.ui.studio

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Dimension
import com.example.data.NodeRole
import com.example.data.NodeShape
import com.example.engine.Engine2DCanvas
import com.example.engine.Engine3DCanvas
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.QuantumAmber
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.QuantumMagenta
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    viewModel: StudioViewModel,
    onBackToHub: () -> Unit,
) {
    BackHandler { onBackToHub() }

    val context = LocalContext.current
    val project by viewModel.project.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedNodeId by viewModel.selectedNodeId.collectAsStateWithLifecycle()
    val selectedWidgetId by viewModel.selectedWidgetId.collectAsStateWithLifecycle()
    val runtime by viewModel.runtime.collectAsStateWithLifecycle()
    val yawDeg by viewModel.yawDeg.collectAsStateWithLifecycle()
    val pitchDeg by viewModel.pitchDeg.collectAsStateWithLifecycle()
    val cameraDistance by viewModel.cameraDistance.collectAsStateWithLifecycle()
    val wireframe by viewModel.wireframe.collectAsStateWithLifecycle()
    val showGrid by viewModel.showGrid.collectAsStateWithLifecycle()
    val gridSnap by viewModel.gridSnap.collectAsStateWithLifecycle()
    val isUiRunMode by viewModel.isUiRunMode.collectAsStateWithLifecycle()
    val isDirty by viewModel.isDirty.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val snackbar by viewModel.snackbar.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showExportDialog by remember { mutableStateOf(false) }

    // Real-time 60fps simulation loop when Play Mode is active
    LaunchedEffect(runtime.isPlaying) {
        if (!runtime.isPlaying) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            viewModel.tickSimulation(dt)
        }
    }

    LaunchedEffect(snackbar) {
        snackbar?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val shareSpec: () -> Unit = {
        showExportDialog = true
    }

    val selectedNode = project.nodes.firstOrNull { it.nodeId == selectedNodeId }
    val selectedWidget = project.widgets.firstOrNull { it.widgetId == selectedWidgetId }

    Scaffold(
        containerColor = VoidBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepSlate,
                    titleContentColor = TextPrimary,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier.testTag("studio_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to projects",
                            tint = TextPrimary,
                        )
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = project.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (isDirty) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(QuantumAmber, CircleShape),
                                )
                            }
                        }
                        Text(
                            text = "${project.dimensionEnum.label} • ${project.typeEnum.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                },
                actions = {
                    // Live 2D / 3D Switcher pill
                    Surface(
                        onClick = viewModel::toggleDimension,
                        color = StudioCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("dimension_toggle_button"),
                    ) {
                        Text(
                            text = project.dimensionEnum.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = QuantumCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = viewModel.canUndo(),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo",
                            tint = if (viewModel.canUndo()) TextSecondary else StudioBorder,
                        )
                    }
                    IconButton(
                        onClick = viewModel::saveToCloud,
                        enabled = !isSaving,
                        modifier = Modifier.testTag("save_project_button"),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = QuantumCyan,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = "Save to cloud",
                                tint = if (isDirty) QuantumAmber else QuantumEmerald,
                            )
                        }
                    }
                    IconButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.testTag("studio_download_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Download project",
                            tint = QuantumCyan,
                        )
                    }
                    // Play / Stop toggle
                    Surface(
                        onClick = viewModel::togglePlay,
                        color = if (runtime.isPlaying) QuantumMagenta else QuantumEmerald,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("play_stop_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (runtime.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (runtime.isPlaying) "Stop" else "Play",
                                tint = VoidBlack,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (runtime.isPlaying) "Stop" else "Play",
                                style = MaterialTheme.typography.labelLarge,
                                color = VoidBlack,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DeepSlate,
                contentColor = TextPrimary,
            ) {
                StudioTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        StudioTab.SCENE -> Icons.Rounded.ViewInAr
                        StudioTab.UI_BUILDER -> Icons.Rounded.AutoAwesomeMosaic
                        StudioTab.LOGIC -> Icons.Rounded.Hub
                        StudioTab.INSPECT -> Icons.Rounded.Tune
                    }
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { viewModel.setTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = QuantumCyan,
                            selectedTextColor = QuantumCyan,
                            indicatorColor = QuantumCyan.copy(alpha = 0.16f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                        ),
                        modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isSplitPane = maxWidth >= 760.dp

            if (isSplitPane) {
                // Canonical Tablet/Expanded Supporting Pane layout
                Row(modifier = Modifier.fillMaxSize()) {
                    ViewportPane(
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight(),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(StudioBorder),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        when (activeTab) {
                            StudioTab.UI_BUILDER -> SoftwareBuilderPane(
                                widgets = project.widgets,
                                selectedWidgetId = selectedWidgetId,
                                runtime = runtime,
                                isRunMode = isUiRunMode,
                                onToggleRunMode = viewModel::setUiRunMode,
                                onAddWidget = viewModel::addWidget,
                                onSelectWidget = viewModel::selectWidget,
                                onMoveWidget = viewModel::moveWidget,
                                onDeleteWidget = viewModel::deleteWidget,
                                onTriggerAction = viewModel::triggerWidgetAction,
                                onUpdateInputText = viewModel::updateInputText,
                                onToggleSwitch = viewModel::toggleRuntimeSwitch,
                            )
                            StudioTab.LOGIC -> LogicEditorPane(
                                rules = project.rules,
                                nodes = project.nodes,
                                onAddRule = viewModel::addRule,
                                onUpdateRule = viewModel::updateRule,
                                onDeleteRule = viewModel::deleteRule,
                                onTestRule = viewModel::testRule,
                            )
                            else -> InspectorPane(
                                project = project,
                                selectedNode = selectedNode,
                                selectedWidget = selectedWidget,
                                wireframe = wireframe,
                                showGrid = showGrid,
                                gridSnap = gridSnap,
                                onUpdateNode = viewModel::updateNode,
                                onDuplicateNode = viewModel::duplicateSelectedNode,
                                onDeleteNode = viewModel::deleteNode,
                                onUpdateWidget = viewModel::updateWidget,
                                onUpdateWorld = viewModel::updateWorld,
                                onToggleWireframe = viewModel::toggleWireframe,
                                onToggleGrid = viewModel::toggleGrid,
                                onToggleGridSnap = viewModel::toggleGridSnap,
                                onShareSpec = shareSpec,
                            )
                        }
                    }
                }
            } else {
                when (activeTab) {
                    StudioTab.SCENE -> ViewportPane(viewModel = viewModel)
                    StudioTab.UI_BUILDER -> SoftwareBuilderPane(
                        widgets = project.widgets,
                        selectedWidgetId = selectedWidgetId,
                        runtime = runtime,
                        isRunMode = isUiRunMode,
                        onToggleRunMode = viewModel::setUiRunMode,
                        onAddWidget = viewModel::addWidget,
                        onSelectWidget = viewModel::selectWidget,
                        onMoveWidget = viewModel::moveWidget,
                        onDeleteWidget = viewModel::deleteWidget,
                        onTriggerAction = viewModel::triggerWidgetAction,
                        onUpdateInputText = viewModel::updateInputText,
                        onToggleSwitch = viewModel::toggleRuntimeSwitch,
                    )
                    StudioTab.LOGIC -> LogicEditorPane(
                        rules = project.rules,
                        nodes = project.nodes,
                        onAddRule = viewModel::addRule,
                        onUpdateRule = viewModel::updateRule,
                        onDeleteRule = viewModel::deleteRule,
                        onTestRule = viewModel::testRule,
                    )
                    StudioTab.INSPECT -> InspectorPane(
                        project = project,
                        selectedNode = selectedNode,
                        selectedWidget = selectedWidget,
                        wireframe = wireframe,
                        showGrid = showGrid,
                        gridSnap = gridSnap,
                        onUpdateNode = viewModel::updateNode,
                        onDuplicateNode = viewModel::duplicateSelectedNode,
                        onDeleteNode = viewModel::deleteNode,
                        onUpdateWidget = viewModel::updateWidget,
                        onUpdateWorld = viewModel::updateWorld,
                        onToggleWireframe = viewModel::toggleWireframe,
                        onToggleGrid = viewModel::toggleGrid,
                        onToggleGridSnap = viewModel::toggleGridSnap,
                        onShareSpec = shareSpec,
                    )
                }
            }
        }
    }

    if (showExportDialog) {
        PlatformExportDialog(
            project = project,
            onSelectPlatform = { plat ->
                viewModel.updateWorld { it.copy(targetPlatform = plat.name) }
            },
            onDismiss = { showExportDialog = false },
        )
    }
}

@Composable
private fun ViewportPane(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier,
) {
    val project by viewModel.project.collectAsStateWithLifecycle()
    val selectedNodeId by viewModel.selectedNodeId.collectAsStateWithLifecycle()
    val runtime by viewModel.runtime.collectAsStateWithLifecycle()
    val yawDeg by viewModel.yawDeg.collectAsStateWithLifecycle()
    val pitchDeg by viewModel.pitchDeg.collectAsStateWithLifecycle()
    val cameraDistance by viewModel.cameraDistance.collectAsStateWithLifecycle()
    val wireframe by viewModel.wireframe.collectAsStateWithLifecycle()
    val showGrid by viewModel.showGrid.collectAsStateWithLifecycle()
    val gridSnap by viewModel.gridSnap.collectAsStateWithLifecycle()

    val bgColor = parseHexColor(project.bgColorHex, VoidBlack)
    val is3D = project.dimensionEnum == Dimension.D3

    Column(modifier = modifier.fillMaxSize()) {
        // Object add palette bar (Edit mode)
        AnimatedVisibility(visible = !runtime.isPlaying) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepSlate),
            ) {
                val quickAdds = listOf(
                    Triple("Cube", NodeShape.CUBE, NodeRole.STATIC),
                    Triple("Orb", NodeShape.SPHERE, NodeRole.STATIC),
                    Triple("Pyramid", NodeShape.PYRAMID, NodeRole.STATIC),
                    Triple("Crystal", NodeShape.DIAMOND, NodeRole.COLLECTIBLE),
                    Triple("Platform", NodeShape.PLATFORM, NodeRole.STATIC),
                    Triple("UI Panel", NodeShape.PANEL, NodeRole.STATIC),
                    Triple("Player", NodeShape.CUBE, NodeRole.PLAYER),
                    Triple("Bounce", NodeShape.PLATFORM, NodeRole.BOUNCE),
                    Triple("Hazard", NodeShape.SPHERE, NodeRole.HAZARD),
                )
                items(quickAdds) { (label, shape, role) ->
                    val tint = when (role) {
                        NodeRole.PLAYER -> QuantumCyan
                        NodeRole.COLLECTIBLE -> QuantumAmber
                        NodeRole.HAZARD -> QuantumMagenta
                        NodeRole.BOUNCE -> QuantumEmerald
                        else -> TextSecondary
                    }
                    Surface(
                        onClick = { viewModel.addNode(shape, role) },
                        color = StudioCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (role != NodeRole.STATIC) tint.copy(0.45f) else StudioBorder),
                        modifier = Modifier.testTag("add_node_${label.lowercase().replace(' ', '_')}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = tint, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Main Interactive Canvas Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (is3D) {
                Engine3DCanvas(
                    nodes = runtime.nodes,
                    selectedNodeId = selectedNodeId,
                    backgroundColor = bgColor,
                    yawDeg = yawDeg,
                    pitchDeg = pitchDeg,
                    cameraDistance = cameraDistance,
                    wireframe = wireframe,
                    showGrid = showGrid,
                    isPlaying = runtime.isPlaying,
                    onOrbit = viewModel::orbitCamera,
                    onSelectNode = viewModel::onViewportTapNode,
                )
            } else {
                Engine2DCanvas(
                    nodes = runtime.nodes,
                    selectedNodeId = selectedNodeId,
                    backgroundColor = bgColor,
                    showGrid = showGrid,
                    gridSnap = gridSnap,
                    isPlaying = runtime.isPlaying,
                    onSelectNode = viewModel::onViewportTapNode,
                    onMoveNode = viewModel::moveNode2D,
                )
            }

            // Top-left live HUD pill
            Surface(
                color = VoidBlack.copy(alpha = 0.72f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (runtime.isPlaying) "PLAYING" else "EDIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (runtime.isPlaying) QuantumEmerald else QuantumCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (runtime.isPlaying) "Score ${runtime.score}" else "${project.nodes.size} obj",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                    )
                    if (is3D) {
                        Text(
                            text = "Y ${yawDeg.toInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Top-right Viewport quick tools
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(onClick = viewModel::toggleGrid) {
                    Icon(
                        Icons.Rounded.GridOn,
                        contentDescription = "Toggle grid",
                        tint = if (showGrid) QuantumCyan else TextSecondary,
                    )
                }
                if (is3D) {
                    IconButton(onClick = { viewModel.zoomCamera(-1.4f) }) {
                        Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in", tint = TextPrimary)
                    }
                    IconButton(onClick = { viewModel.zoomCamera(1.4f) }) {
                        Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out", tint = TextPrimary)
                    }
                    IconButton(onClick = viewModel::resetCamera) {
                        Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Reset camera", tint = QuantumAmber)
                    }
                }
            }

            // Toast overlay inside viewport during Play Mode
            androidx.compose.animation.AnimatedVisibility(
                visible = runtime.isPlaying && runtime.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp),
            ) {
                Surface(
                    color = QuantumAmber.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = runtime.toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = VoidBlack,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            // Play Mode tactile controls (D-Pad + Jump)
            if (runtime.isPlaying) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    // Directional pad
                    Surface(
                        color = VoidBlack.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { viewModel.setMoveInput(-1f, 0f) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Move Left", tint = TextPrimary)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { viewModel.setMoveInput(0f, -1f) }) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, "Move Forward", tint = TextPrimary)
                                }
                                IconButton(onClick = { viewModel.setMoveInput(0f, 1f) }) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, "Move Back", tint = TextPrimary)
                                }
                            }
                            IconButton(onClick = { viewModel.setMoveInput(1f, 0f) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Move Right", tint = TextPrimary)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { viewModel.setMoveInput(0f, 0f) },
                            color = StudioCard.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                        ) {
                            Text(
                                "Idle",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            )
                        }
                        Surface(
                            onClick = viewModel::jumpPlayer,
                            color = QuantumCyan,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("play_jump_button"),
                        ) {
                            Text(
                                "JUMP",
                                style = MaterialTheme.typography.labelLarge,
                                color = VoidBlack,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            )
                        }
                    }
                }
            } else {
                // Bottom hint strip in edit mode
                Surface(
                    color = VoidBlack.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                ) {
                    Text(
                        text = if (is3D) {
                            "Drag to orbit 3D • Tap object to select"
                        } else {
                            "Drag objects to move • Tap to inspect"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
