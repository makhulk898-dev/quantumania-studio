package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.NodeRole
import com.example.data.NodeShape
import com.example.data.QuantumProject
import com.example.data.SceneNode
import com.example.data.TargetPlatform
import com.example.data.UiWidget
import com.example.data.WidgetAction
import com.example.ui.theme.QuantumAmber
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.QuantumMagenta
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioColorSwatches
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

@Composable
fun InspectorPane(
    project: QuantumProject,
    selectedNode: SceneNode?,
    selectedWidget: UiWidget?,
    wireframe: Boolean,
    showGrid: Boolean,
    gridSnap: Boolean,
    onUpdateNode: (String, (SceneNode) -> SceneNode) -> Unit,
    onDuplicateNode: () -> Unit,
    onDeleteNode: (String) -> Unit,
    onUpdateWidget: (String, (UiWidget) -> UiWidget) -> Unit,
    onUpdateWorld: ((QuantumProject) -> QuantumProject) -> Unit,
    onToggleWireframe: () -> Unit,
    onToggleGrid: () -> Unit,
    onToggleGridSnap: () -> Unit,
    onShareSpec: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (selectedNode != null) {
            item {
                SectionCard(title = "SELECTED OBJECT", accent = QuantumCyan) {
                    OutlinedTextField(
                        value = selectedNode.label,
                        onValueChange = { txt -> onUpdateNode(selectedNode.nodeId) { it.copy(label = txt.take(40)) } },
                        label = { Text("Label") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("SHAPE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NodeShape.entries) { shape ->
                            val selected = selectedNode.shapeEnum == shape
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateNode(selectedNode.nodeId) { it.copy(shape = shape.name) } },
                                label = { Text(shape.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumCyan.copy(0.2f),
                                    selectedLabelColor = QuantumCyan,
                                    containerColor = StudioSurface,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }

                    Text("PHYSICS ROLE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NodeRole.entries) { role ->
                            val selected = selectedNode.roleEnum == role
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateNode(selectedNode.nodeId) { it.copy(role = role.name) } },
                                label = { Text(role.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumEmerald.copy(0.2f),
                                    selectedLabelColor = QuantumEmerald,
                                    containerColor = StudioSurface,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }

                    Text("COLOR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    ColorSwatchRow(selectedNode.colorHex) { hex ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(colorHex = hex) }
                    }

                    SliderRow("Pos X", selectedNode.x.toFloat(), -5f..5f, QuantumMagenta) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(x = v.toDouble()) }
                    }
                    SliderRow("Pos Y", selectedNode.y.toFloat(), -4f..4f, QuantumEmerald) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(y = v.toDouble()) }
                    }
                    SliderRow("Pos Z", selectedNode.z.toFloat(), -5f..5f, QuantumCyan) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(z = v.toDouble()) }
                    }
                    SliderRow("Rotate Y", selectedNode.rotY.toFloat(), -180f..180f, QuantumAmber) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(rotY = v.toDouble()) }
                    }
                    SliderRow("Scale X", selectedNode.scaleX.toFloat(), 0.3f..6.5f, TextSecondary) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(scaleX = v.toDouble()) }
                    }
                    SliderRow("Scale Y", selectedNode.scaleY.toFloat(), 0.2f..4.0f, TextSecondary) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(scaleY = v.toDouble()) }
                    }
                    SliderRow("Spin Speed", selectedNode.spinSpeed.toFloat(), -120f..120f, QuantumAmber) { v ->
                        onUpdateNode(selectedNode.nodeId) { it.copy(spinSpeed = v.toDouble()) }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onDuplicateNode,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, StudioBorder),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp), tint = QuantumCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clone", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { onDeleteNode(selectedNode.nodeId) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, QuantumMagenta.copy(0.55f)),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(16.dp), tint = QuantumMagenta)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete", color = QuantumMagenta)
                        }
                    }
                }
            }
        }

        if (selectedWidget != null) {
            item {
                SectionCard(title = "SELECTED UI WIDGET", accent = QuantumAmber) {
                    OutlinedTextField(
                        value = selectedWidget.label,
                        onValueChange = { txt -> onUpdateWidget(selectedWidget.widgetId) { it.copy(label = txt.take(60)) } },
                        label = { Text("Label / Text") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = selectedWidget.subtitle,
                        onValueChange = { txt -> onUpdateWidget(selectedWidget.widgetId) { it.copy(subtitle = txt.take(120)) } },
                        label = { Text("Subtitle / Placeholder") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("BUTTON ACTION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WidgetAction.entries) { act ->
                            FilterChip(
                                selected = selectedWidget.actionEnum == act,
                                onClick = { onUpdateWidget(selectedWidget.widgetId) { it.copy(actionType = act.name) } },
                                label = { Text(act.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumAmber.copy(0.2f),
                                    selectedLabelColor = QuantumAmber,
                                    containerColor = StudioSurface,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }
                    SliderRow("Default Value", selectedWidget.valueNumber.toFloat(), 0f..100f, QuantumAmber) { v ->
                        onUpdateWidget(selectedWidget.widgetId) { it.copy(valueNumber = v.toDouble()) }
                    }
                    Text("ACCENT", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    ColorSwatchRow(selectedWidget.accentHex) { hex ->
                        onUpdateWidget(selectedWidget.widgetId) { it.copy(accentHex = hex) }
                    }
                }
            }
        }

        item {
            SectionCard(title = "WORLD & PROJECT SETTINGS", accent = QuantumEmerald) {
                OutlinedTextField(
                    value = project.name,
                    onValueChange = { txt -> onUpdateWorld { it.copy(name = txt.take(60)) } },
                    label = { Text("Project Name") },
                    singleLine = true,
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                SliderRow("Gravity (m/s²)", project.gravity.toFloat(), -15f..25f, QuantumCyan) { v ->
                    onUpdateWorld { it.copy(gravity = v.toDouble()) }
                }
                Text("VIEWPORT BACKGROUND", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                ColorSwatchRow(
                    selectedHex = project.bgColorHex,
                    swatches = listOf("#080C16", "#0B1120", "#10162B", "#141026", "#0A1B1E", "#1B1218"),
                ) { hex ->
                    onUpdateWorld { it.copy(bgColorHex = hex) }
                }
                ToggleRow("Wireframe Overlay (3D)", wireframe, onToggleWireframe)
                ToggleRow("Show Editor Grid", showGrid, onToggleGrid)
                ToggleRow("Snap to Grid (2D)", gridSnap, onToggleGridSnap)
                Text("TARGET BUILD PLATFORM", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TargetPlatform.entries) { plat ->
                        FilterChip(
                            selected = project.platformEnum == plat,
                            onClick = { onUpdateWorld { it.copy(targetPlatform = plat.name) } },
                            label = { Text(plat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = QuantumCyan.copy(0.2f),
                                selectedLabelColor = QuantumCyan,
                                containerColor = StudioSurface,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }
                Button(
                    onClick = onShareSpec,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioSurface,
                        contentColor = QuantumCyan,
                    ),
                    border = BorderStroke(1.dp, QuantumCyan.copy(0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Build & Export (Android / PC / Linux)")
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        color = StudioCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = accent)
            content()
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    color: Color,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                text = String.format("%.1f", value),
                style = MaterialTheme.typography.labelMedium,
                color = color,
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = { raw ->
                val snapped = (raw * 10f).roundToInt() / 10f
                onValueChange(snapped)
            },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = StudioBorder,
            ),
            modifier = Modifier.height(34.dp),
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidBlack,
                checkedTrackColor = QuantumCyan,
            ),
        )
    }
}

@Composable
private fun ColorSwatchRow(
    selectedHex: String,
    swatches: List<String> = StudioColorSwatches,
    onSelect: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(swatches) { hex ->
            val color = parseHexColor(hex)
            val isSelected = hex.equals(selectedHex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) Color.White else StudioBorder,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(Icons.Rounded.Check, "Selected", tint = VoidBlack, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = QuantumCyan,
    unfocusedBorderColor = StudioBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = QuantumCyan,
    unfocusedLabelColor = TextSecondary,
)
