package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UiWidget
import com.example.data.WidgetAction
import com.example.data.WidgetType
import com.example.engine.RuntimeState
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.QuantumAmber
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.QuantumEmerald
import com.example.ui.theme.QuantumMagenta
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.parseHexColor

@Composable
fun SoftwareBuilderPane(
    widgets: List<UiWidget>,
    selectedWidgetId: String?,
    runtime: RuntimeState,
    isRunMode: Boolean,
    onToggleRunMode: (Boolean) -> Unit,
    onAddWidget: (WidgetType) -> Unit,
    onSelectWidget: (String) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onTriggerAction: (WidgetAction, String) -> Unit,
    onUpdateInputText: (String) -> Unit,
    onToggleSwitch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Top mode toggle bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (isRunMode) "LIVE APP PREVIEW" else "UI COMPONENT CANVAS",
                style = MaterialTheme.typography.labelMedium,
                color = if (isRunMode) QuantumEmerald else QuantumAmber,
            )
            Surface(
                onClick = { onToggleRunMode(!isRunMode) },
                color = if (isRunMode) QuantumEmerald.copy(0.2f) else StudioCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (isRunMode) QuantumEmerald else StudioBorder),
                modifier = Modifier.testTag("toggle_ui_run_mode"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isRunMode) Icons.Rounded.Edit else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isRunMode) QuantumEmerald else QuantumAmber,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRunMode) "Design Mode" else "Test App",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isRunMode) QuantumEmerald else TextPrimary,
                    )
                }
            }
        }

        // Widget Palette strip (Design mode only)
        if (!isRunMode) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp),
            ) {
                items(WidgetType.entries) { type ->
                    Surface(
                        onClick = { onAddWidget(type) },
                        color = StudioSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.testTag("add_widget_${type.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = QuantumAmber,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }
        }

        // App Screen Frame
        Surface(
            color = DeepSlate,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                width = if (isRunMode) 1.6.dp else 1.dp,
                color = if (isRunMode) QuantumEmerald.copy(0.55f) else StudioBorder,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            if (widgets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No UI widgets yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap any component chip above to assemble a working software screen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(widgets, key = { it.widgetId }) { widget ->
                        val isSelected = !isRunMode && widget.widgetId == selectedWidgetId
                        WidgetBlockItem(
                            widget = widget,
                            isSelected = isSelected,
                            isRunMode = isRunMode,
                            runtime = runtime,
                            onSelect = { onSelectWidget(widget.widgetId) },
                            onMoveUp = { onMoveWidget(widget.widgetId, -1) },
                            onMoveDown = { onMoveWidget(widget.widgetId, 1) },
                            onDelete = { onDeleteWidget(widget.widgetId) },
                            onTriggerAction = onTriggerAction,
                            onUpdateInputText = onUpdateInputText,
                            onToggleSwitch = onToggleSwitch,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetBlockItem(
    widget: UiWidget,
    isSelected: Boolean,
    isRunMode: Boolean,
    runtime: RuntimeState,
    onSelect: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onTriggerAction: (WidgetAction, String) -> Unit,
    onUpdateInputText: (String) -> Unit,
    onToggleSwitch: () -> Unit,
) {
    val accent = parseHexColor(widget.accentHex, QuantumAmber)

    Surface(
        color = if (isSelected) accent.copy(0.08f) else Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        border = if (!isRunMode) {
            BorderStroke(if (isSelected) 1.6.dp else 1.dp, if (isSelected) accent else StudioBorder.copy(0.5f))
        } else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isRunMode, onClick = onSelect),
    ) {
        Column(modifier = Modifier.padding(if (isRunMode) 2.dp else 10.dp)) {
            when (widget.typeEnum) {
                WidgetType.HEADER -> {
                    Text(
                        text = widget.label,
                        fontSize = widget.fontSize.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    if (widget.subtitle.isNotBlank()) {
                        Text(
                            text = widget.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                WidgetType.TEXT -> {
                    Text(
                        text = widget.label,
                        fontSize = widget.fontSize.sp,
                        color = TextSecondary,
                    )
                }
                WidgetType.BUTTON -> {
                    Button(
                        onClick = {
                            if (isRunMode) {
                                onTriggerAction(widget.actionEnum, widget.actionMessage)
                            } else {
                                onSelect()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = VoidBlack,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text(
                            text = widget.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                WidgetType.INPUT -> {
                    OutlinedTextField(
                        value = if (isRunMode) runtime.appInputText else "",
                        onValueChange = { if (isRunMode) onUpdateInputText(it) },
                        label = { Text(widget.label) },
                        placeholder = { Text(widget.subtitle.ifBlank { "Type here..." }) },
                        readOnly = !isRunMode,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = accent,
                            unfocusedLabelColor = TextSecondary,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                WidgetType.COUNTER -> {
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(widget.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                if (widget.subtitle.isNotBlank()) {
                                    Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isRunMode) {
                                    IconButton(onClick = { onTriggerAction(WidgetAction.DECREMENT, "") }) {
                                        Icon(Icons.Rounded.Remove, "Decrement", tint = TextSecondary)
                                    }
                                }
                                Text(
                                    text = "${if (isRunMode) runtime.appCounter else widget.valueNumber.toInt()}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                )
                                if (isRunMode) {
                                    IconButton(onClick = { onTriggerAction(WidgetAction.INCREMENT, "") }) {
                                        Icon(Icons.Rounded.Add, "Increment", tint = accent)
                                    }
                                }
                            }
                        }
                    }
                }
                WidgetType.PROGRESS -> {
                    val progress = if (isRunMode) runtime.appProgress else (widget.valueNumber / 100.0).toFloat().coerceIn(0f, 1f)
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(widget.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = accent,
                                trackColor = StudioBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                        }
                    }
                }
                WidgetType.TOGGLE -> {
                    val checked = if (isRunMode) runtime.appToggle else widget.valueBool
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(widget.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                if (widget.subtitle.isNotBlank()) {
                                    Text(widget.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Switch(
                                checked = checked,
                                onCheckedChange = { if (isRunMode) onToggleSwitch() else onSelect() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = VoidBlack,
                                    checkedTrackColor = accent,
                                ),
                            )
                        }
                    }
                }
                WidgetType.CARD -> {
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, accent.copy(0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(widget.label, style = MaterialTheme.typography.titleSmall, color = accent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                widget.subtitle.ifBlank { "Card description" },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
                WidgetType.CHART -> {
                    val bars = listOf(0.42f, 0.72f, 0.55f, 0.88f, 0.64f, ((runtime.appCounter % 10) / 10f).coerceAtLeast(0.28f))
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(widget.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                bars.forEach { frac ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height((72f * frac).dp)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(accent.copy(alpha = 0.35f + frac * 0.65f)),
                                    )
                                }
                            }
                        }
                    }
                }
                WidgetType.SPACER -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!isRunMode) {
                            Text("— Spacer —", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }

            if (isSelected && !isRunMode) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = widget.typeEnum.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onMoveUp) {
                        Icon(Icons.Rounded.ArrowUpward, "Move up", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoveDown) {
                        Icon(Icons.Rounded.ArrowDownward, "Move down", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, "Delete widget", tint = QuantumMagenta, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
