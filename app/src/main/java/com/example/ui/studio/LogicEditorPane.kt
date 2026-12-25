package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LogicRule
import com.example.data.RuleAction
import com.example.data.RuleTrigger
import com.example.data.SceneNode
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

@Composable
fun LogicEditorPane(
    rules: List<LogicRule>,
    nodes: List<SceneNode>,
    onAddRule: () -> Unit,
    onUpdateRule: (String, (LogicRule) -> LogicRule) -> Unit,
    onDeleteRule: (String) -> Unit,
    onTestRule: (LogicRule) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "VISUAL LOGIC GRAPH",
                    style = MaterialTheme.typography.labelMedium,
                    color = QuantumMagenta,
                )
                Text(
                    text = "Chain When → Then blocks for gameplay & apps",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Button(
                onClick = onAddRule,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = QuantumMagenta,
                    contentColor = TextPrimary,
                ),
                modifier = Modifier.testTag("add_logic_rule_button"),
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Block")
            }
        }

        if (rules.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = QuantumMagenta,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No logic blocks yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Add a rule to make objects bounce on tap, spin on timers, award points, or display alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(rules, key = { it.ruleId }) { rule ->
                    RuleNodeCard(
                        rule = rule,
                        nodes = nodes,
                        onUpdate = { transform -> onUpdateRule(rule.ruleId, transform) },
                        onDelete = { onDeleteRule(rule.ruleId) },
                        onTest = { onTestRule(rule) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleNodeCard(
    rule: LogicRule,
    nodes: List<SceneNode>,
    onUpdate: ((LogicRule) -> LogicRule) -> Unit,
    onDelete: () -> Unit,
    onTest: () -> Unit,
) {
    Surface(
        color = StudioCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            if (rule.enabled) QuantumMagenta.copy(alpha = 0.45f) else StudioBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (rule.enabled) QuantumMagenta else TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = rule.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                }
                Switch(
                    checked = rule.enabled,
                    onCheckedChange = { checked -> onUpdate { it.copy(enabled = checked) } },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidBlack,
                        checkedTrackColor = QuantumEmerald,
                    ),
                )
            }

            // Visual WHEN -> THEN connector row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DropdownChipSelector(
                    label = "WHEN",
                    value = rule.triggerEnum.label,
                    accent = QuantumCyan,
                    options = RuleTrigger.entries.map { it.name to it.label },
                    onSelect = { name -> onUpdate { it.copy(trigger = name) } },
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Then",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
                DropdownChipSelector(
                    label = "THEN",
                    value = rule.actionEnum.label,
                    accent = QuantumAmber,
                    options = RuleAction.entries.map { it.name to it.label },
                    onSelect = { name -> onUpdate { it.copy(action = name) } },
                    modifier = Modifier.weight(1f),
                )
            }

            // Target selector
            val targetName = if (rule.targetNodeId.isBlank()) {
                "Any / Player"
            } else {
                nodes.firstOrNull { it.nodeId == rule.targetNodeId }?.label ?: "Any / Player"
            }
            DropdownChipSelector(
                label = "TARGET OBJECT",
                value = targetName,
                accent = QuantumEmerald,
                options = listOf("" to "Any / Player") + nodes.map { it.nodeId to it.label },
                onSelect = { id -> onUpdate { it.copy(targetNodeId = id) } },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = rule.paramValue,
                onValueChange = { v -> onUpdate { it.copy(paramValue = v.take(64)) } },
                label = { Text("Parameter (force, color #hex, or message)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = QuantumMagenta,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = QuantumMagenta,
                    unfocusedLabelColor = TextSecondary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onTest,
                    color = QuantumEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, QuantumEmerald.copy(0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = QuantumEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fire Rule", style = MaterialTheme.typography.labelLarge, color = QuantumEmerald)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, "Delete rule", tint = QuantumMagenta)
                }
            }
        }
    }
}

@Composable
private fun DropdownChipSelector(
    label: String,
    value: String,
    accent: Color,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            color = accent.copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = StudioSurface,
        ) {
            options.forEach { (key, title) ->
                DropdownMenuItem(
                    text = { Text(title, color = TextPrimary) },
                    onClick = {
                        expanded = false
                        onSelect(key)
                    },
                )
            }
        }
    }
}
