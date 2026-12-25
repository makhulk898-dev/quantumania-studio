package com.example.ui.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Dimension
import com.example.data.LogicRule
import com.example.data.NodeRole
import com.example.data.NodeShape
import com.example.data.ProjectRepository
import com.example.data.ProjectType
import com.example.data.QuantumProject
import com.example.data.RuleAction
import com.example.data.RuleTrigger
import com.example.data.SceneNode
import com.example.data.UiWidget
import com.example.data.WidgetAction
import com.example.data.WidgetType
import com.example.engine.RuntimeState
import com.example.engine.SimulationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

enum class StudioTab(val label: String) {
    SCENE("Scene"),
    UI_BUILDER("UI Builder"),
    LOGIC("Logic"),
    INSPECT("Inspect"),
}

class StudioViewModel(
    private val repository: ProjectRepository,
    initialProject: QuantumProject,
) : ViewModel() {

    private val _project = MutableStateFlow(initialProject)
    val project: StateFlow<QuantumProject> = _project.asStateFlow()

    private val _activeTab = MutableStateFlow(
        if (initialProject.typeEnum == ProjectType.SOFTWARE && initialProject.dimensionEnum == Dimension.D2) {
            StudioTab.UI_BUILDER
        } else {
            StudioTab.SCENE
        }
    )
    val activeTab: StateFlow<StudioTab> = _activeTab.asStateFlow()

    private val _selectedNodeId = MutableStateFlow(initialProject.nodes.firstOrNull()?.nodeId)
    val selectedNodeId: StateFlow<String?> = _selectedNodeId.asStateFlow()

    private val _selectedWidgetId = MutableStateFlow(initialProject.widgets.firstOrNull()?.widgetId)
    val selectedWidgetId: StateFlow<String?> = _selectedWidgetId.asStateFlow()

    private val _runtime = MutableStateFlow(RuntimeState.fromProject(initialProject, isPlaying = false))
    val runtime: StateFlow<RuntimeState> = _runtime.asStateFlow()

    private val _yawDeg = MutableStateFlow(36f)
    val yawDeg: StateFlow<Float> = _yawDeg.asStateFlow()

    private val _pitchDeg = MutableStateFlow(22f)
    val pitchDeg: StateFlow<Float> = _pitchDeg.asStateFlow()

    private val _cameraDistance = MutableStateFlow(9.8f)
    val cameraDistance: StateFlow<Float> = _cameraDistance.asStateFlow()

    private val _wireframe = MutableStateFlow(false)
    val wireframe: StateFlow<Boolean> = _wireframe.asStateFlow()

    private val _showGrid = MutableStateFlow(true)
    val showGrid: StateFlow<Boolean> = _showGrid.asStateFlow()

    private val _gridSnap = MutableStateFlow(true)
    val gridSnap: StateFlow<Boolean> = _gridSnap.asStateFlow()

    private val _isUiRunMode = MutableStateFlow(false)
    val isUiRunMode: StateFlow<Boolean> = _isUiRunMode.asStateFlow()

    private val _isDirty = MutableStateFlow(false)
    val isDirty: StateFlow<Boolean> = _isDirty.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _snackbar = MutableStateFlow<String?>(null)
    val snackbar: StateFlow<String?> = _snackbar.asStateFlow()

    private val undoStack = ArrayDeque<QuantumProject>()

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    private fun pushUndo() {
        if (undoStack.size >= 25) undoStack.removeFirst()
        undoStack.addLast(_project.value)
    }

    private fun mutateProject(transform: (QuantumProject) -> QuantumProject) {
        pushUndo()
        val updated = transform(_project.value)
        _project.value = updated
        _isDirty.value = true
        if (!_runtime.value.isPlaying) {
            _runtime.value = RuntimeState.fromProject(updated, isPlaying = false)
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val previous = undoStack.removeLast()
        _project.value = previous
        _isDirty.value = true
        if (!_runtime.value.isPlaying) {
            _runtime.value = RuntimeState.fromProject(previous, isPlaying = false)
        }
        _snackbar.value = "Undid last change"
    }

    fun setTab(tab: StudioTab) {
        _activeTab.value = tab
    }

    fun setUiRunMode(run: Boolean) {
        _isUiRunMode.value = run
        if (run) {
            _runtime.value = RuntimeState.fromProject(_project.value, isPlaying = _runtime.value.isPlaying)
        }
    }

    fun toggleDimension() {
        mutateProject { p ->
            val next = if (p.dimensionEnum == Dimension.D3) Dimension.D2 else Dimension.D3
            p.copy(dimension = next.name)
        }
        val mode = _project.value.dimensionEnum.label
        _snackbar.value = "Switched viewport to $mode"
    }

    fun toggleWireframe() {
        _wireframe.value = !_wireframe.value
    }

    fun toggleGrid() {
        _showGrid.value = !_showGrid.value
    }

    fun toggleGridSnap() {
        _gridSnap.value = !_gridSnap.value
    }

    fun orbitCamera(deltaYaw: Float, deltaPitch: Float) {
        _yawDeg.value = (_yawDeg.value + deltaYaw) % 360f
        _pitchDeg.value = (_pitchDeg.value + deltaPitch).coerceIn(-20f, 82f)
    }

    fun zoomCamera(delta: Float) {
        _cameraDistance.value = (_cameraDistance.value + delta).coerceIn(4.5f, 18.0f)
    }

    fun resetCamera() {
        _yawDeg.value = 36f
        _pitchDeg.value = 22f
        _cameraDistance.value = 9.8f
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun togglePlay() {
        if (_runtime.value.isPlaying) {
            _runtime.value = RuntimeState.fromProject(_project.value, isPlaying = false)
        } else {
            _runtime.value = SimulationEngine.startSimulation(_project.value)
        }
    }

    fun tickSimulation(dt: Float) {
        if (_runtime.value.isPlaying) {
            _runtime.value = SimulationEngine.step(_runtime.value, _project.value, dt)
        }
    }

    fun setMoveInput(x: Float, z: Float) {
        _runtime.value = _runtime.value.copy(moveX = x, moveZ = z)
    }

    fun jumpPlayer() {
        if (!_runtime.value.isPlaying) {
            _runtime.value = SimulationEngine.startSimulation(_project.value)
        }
        _runtime.value = SimulationEngine.jumpPlayer(_runtime.value)
    }

    fun onViewportTapNode(nodeId: String?) {
        if (_runtime.value.isPlaying && nodeId != null) {
            _runtime.value = SimulationEngine.tapNode(_runtime.value, nodeId, _project.value)
        } else {
            _selectedNodeId.value = nodeId
        }
    }

    fun selectWidget(widgetId: String?) {
        _selectedWidgetId.value = widgetId
    }

    fun triggerWidgetAction(action: WidgetAction, message: String) {
        _runtime.value = SimulationEngine.applyWidgetAction(_runtime.value, action, message)
    }

    fun updateInputText(text: String) {
        _runtime.value = _runtime.value.copy(appInputText = text)
    }

    fun toggleRuntimeSwitch() {
        _runtime.value = SimulationEngine.applyWidgetAction(_runtime.value, WidgetAction.TOGGLE_STATE, "")
    }

    // --- Scene Node Operations ---
    fun addNode(shape: NodeShape, role: NodeRole = NodeRole.STATIC) {
        if (_project.value.nodes.size >= QuantumProject.MAX_NODES) {
            _snackbar.value = "Node limit (${QuantumProject.MAX_NODES}) reached"
            return
        }
        val count = _project.value.nodes.size + 1
        val is3D = _project.value.dimensionEnum == Dimension.D3
        val color = when (role) {
            NodeRole.PLAYER -> "#00E5FF"
            NodeRole.COLLECTIBLE -> "#FFB020"
            NodeRole.HAZARD -> "#FF4D7D"
            NodeRole.BOUNCE -> "#10E59B"
            else -> _project.value.accentColorHex
        }
        val offset = ((count % 5) - 2) * 0.75
        val node = SceneNode(
            nodeId = "n_${UUID.randomUUID().toString().take(8)}",
            label = "${shape.label} $count",
            shape = shape.name,
            role = role.name,
            colorHex = color,
            x = offset,
            y = if (shape == NodeShape.PLATFORM) -0.3 else if (is3D) 0.9 else 0.6,
            z = if (is3D) ((count % 3) - 1) * 0.8 else 0.0,
            scaleX = if (shape == NodeShape.PLATFORM) 2.2 else if (shape == NodeShape.PANEL) 2.4 else 0.9,
            scaleY = if (shape == NodeShape.PLATFORM) 0.35 else if (shape == NodeShape.PANEL) 1.5 else 0.9,
            scaleZ = if (shape == NodeShape.PANEL) 0.16 else if (shape == NodeShape.PLATFORM) 2.2 else 0.9,
            spinSpeed = if (role == NodeRole.COLLECTIBLE) 65.0 else 0.0,
        )
        mutateProject { it.copy(nodes = it.nodes + node) }
        _selectedNodeId.value = node.nodeId
        _snackbar.value = "Added ${node.label}"
    }

    fun moveNode2D(nodeId: String, newX: Double, newY: Double) {
        val updated = _project.value.copy(
            nodes = _project.value.nodes.map { n ->
                if (n.nodeId == nodeId) n.copy(x = newX, y = newY) else n
            }
        )
        _project.value = updated
        _isDirty.value = true
        if (!_runtime.value.isPlaying) {
            _runtime.value = RuntimeState.fromProject(updated, isPlaying = false)
        }
    }

    fun updateNode(nodeId: String, transform: (SceneNode) -> SceneNode) {
        mutateProject { p ->
            p.copy(nodes = p.nodes.map { if (it.nodeId == nodeId) transform(it) else it })
        }
    }

    fun duplicateSelectedNode() {
        val src = _project.value.nodes.firstOrNull { it.nodeId == _selectedNodeId.value } ?: return
        if (_project.value.nodes.size >= QuantumProject.MAX_NODES) {
            _snackbar.value = "Node limit reached"
            return
        }
        val copy = src.copy(
            nodeId = "n_${UUID.randomUUID().toString().take(8)}",
            label = "${src.label.take(32)} Copy",
            x = (src.x + 0.9).coerceIn(-6.0, 6.0),
        )
        mutateProject { it.copy(nodes = it.nodes + copy) }
        _selectedNodeId.value = copy.nodeId
    }

    fun deleteNode(nodeId: String) {
        mutateProject { p ->
            p.copy(nodes = p.nodes.filterNot { it.nodeId == nodeId })
        }
        if (_selectedNodeId.value == nodeId) {
            _selectedNodeId.value = _project.value.nodes.firstOrNull()?.nodeId
        }
    }

    // --- UI Widget Operations ---
    fun addWidget(type: WidgetType) {
        if (_project.value.widgets.size >= QuantumProject.MAX_WIDGETS) {
            _snackbar.value = "Widget limit (${QuantumProject.MAX_WIDGETS}) reached"
            return
        }
        val defaultLabel = when (type) {
            WidgetType.HEADER -> "New Section"
            WidgetType.TEXT -> "Describe your app feature here."
            WidgetType.BUTTON -> "Run Action"
            WidgetType.INPUT -> "Enter Value"
            WidgetType.COUNTER -> "Live Counter"
            WidgetType.PROGRESS -> "Completion"
            WidgetType.TOGGLE -> "Feature Flag"
            WidgetType.CARD -> "Status Card"
            WidgetType.CHART -> "Performance"
            WidgetType.SPACER -> "Spacer"
        }
        val widget = UiWidget(
            widgetId = "w_${UUID.randomUUID().toString().take(8)}",
            widgetType = type.name,
            label = defaultLabel,
            subtitle = if (type == WidgetType.CARD || type == WidgetType.HEADER) "Interactive widget block" else "",
            accentHex = _project.value.accentColorHex,
            actionType = if (type == WidgetType.BUTTON) WidgetAction.INCREMENT.name else WidgetAction.NONE.name,
            fontSize = if (type == WidgetType.HEADER) 22 else 15,
        )
        mutateProject { it.copy(widgets = it.widgets + widget) }
        _selectedWidgetId.value = widget.widgetId
        _snackbar.value = "Added ${type.label}"
    }

    fun updateWidget(widgetId: String, transform: (UiWidget) -> UiWidget) {
        mutateProject { p ->
            p.copy(widgets = p.widgets.map { if (it.widgetId == widgetId) transform(it) else it })
        }
    }

    fun moveWidget(widgetId: String, delta: Int) {
        val list = _project.value.widgets.toMutableList()
        val idx = list.indexOfFirst { it.widgetId == widgetId }
        val target = idx + delta
        if (idx < 0 || target !in list.indices) return
        val item = list.removeAt(idx)
        list.add(target, item)
        mutateProject { it.copy(widgets = list) }
    }

    fun deleteWidget(widgetId: String) {
        mutateProject { p -> p.copy(widgets = p.widgets.filterNot { it.widgetId == widgetId }) }
        if (_selectedWidgetId.value == widgetId) {
            _selectedWidgetId.value = _project.value.widgets.firstOrNull()?.widgetId
        }
    }

    // --- Logic Rule Operations ---
    fun addRule() {
        if (_project.value.rules.size >= QuantumProject.MAX_RULES) {
            _snackbar.value = "Rule limit (${QuantumProject.MAX_RULES}) reached"
            return
        }
        val target = _project.value.nodes.firstOrNull()?.nodeId ?: ""
        val rule = LogicRule(
            ruleId = "r_${UUID.randomUUID().toString().take(8)}",
            name = "Rule ${_project.value.rules.size + 1}",
            trigger = RuleTrigger.ON_TAP.name,
            targetNodeId = target,
            action = RuleAction.BOUNCE.name,
            paramValue = "7.0",
            enabled = true,
        )
        mutateProject { it.copy(rules = it.rules + rule) }
    }

    fun updateRule(ruleId: String, transform: (LogicRule) -> LogicRule) {
        mutateProject { p ->
            p.copy(rules = p.rules.map { if (it.ruleId == ruleId) transform(it) else it })
        }
    }

    fun deleteRule(ruleId: String) {
        mutateProject { p -> p.copy(rules = p.rules.filterNot { it.ruleId == ruleId }) }
    }

    fun testRule(rule: LogicRule) {
        _runtime.value = SimulationEngine.applyRule(_runtime.value, rule, _project.value)
        _snackbar.value = "Tested '${rule.name}'"
    }

    // --- World / Project Metadata ---
    fun updateWorld(transform: (QuantumProject) -> QuantumProject) {
        mutateProject(transform)
    }

    fun saveToCloud() {
        val current = _project.value
        if (current.id.isBlank()) {
            _snackbar.value = "Cannot save: missing project ID"
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateProject(current)
            _isSaving.value = false
            result.onSuccess {
                _isDirty.value = false
                _snackbar.value = "Saved to cloud"
            }.onFailure { err ->
                _snackbar.value = err.message ?: "Save failed"
            }
        }
    }
}
