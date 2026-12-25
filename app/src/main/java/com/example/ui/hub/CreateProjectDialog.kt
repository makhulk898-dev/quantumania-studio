package com.example.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Dimension
import com.example.data.ProjectType
import com.example.data.TargetPlatform
import com.example.ui.theme.QuantumAmber
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioColorSwatches
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.parseHexColor

@Composable
fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, type: ProjectType, dimension: Dimension, targetPlatform: TargetPlatform, accentHex: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ProjectType.GAME) }
    var dimension by remember { mutableStateOf(Dimension.D3) }
    var targetPlatform by remember { mutableStateOf(TargetPlatform.CROSS_PLATFORM) }
    var accentHex by remember { mutableStateOf(StudioColorSwatches.first()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = StudioSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "New Studio Project",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close dialog",
                            tint = TextSecondary,
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Project Name") },
                    placeholder = { Text("e.g. Starforge Runner") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = QuantumCyan,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = QuantumCyan,
                        unfocusedLabelColor = TextSecondary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("project_name_input"),
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(240) },
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Short concept or goal") },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = QuantumCyan,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = QuantumCyan,
                        unfocusedLabelColor = TextSecondary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "PROJECT TYPE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ModeSelectCard(
                        title = "Game",
                        subtitle = "Physics & Rules",
                        icon = Icons.Rounded.SportsEsports,
                        selected = type == ProjectType.GAME,
                        accent = QuantumCyan,
                        onClick = { type = ProjectType.GAME },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("type_game_option"),
                    )
                    ModeSelectCard(
                        title = "Software",
                        subtitle = "UI & Actions",
                        icon = Icons.Rounded.AutoAwesomeMosaic,
                        selected = type == ProjectType.SOFTWARE,
                        accent = QuantumAmber,
                        onClick = { type = ProjectType.SOFTWARE },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("type_software_option"),
                    )
                }

                Text(
                    text = "DIMENSION ENGINE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ModeSelectCard(
                        title = "2D Canvas",
                        subtitle = "Flat & Crisp",
                        icon = Icons.Rounded.ViewQuilt,
                        selected = dimension == Dimension.D2,
                        accent = QuantumAmber,
                        onClick = { dimension = Dimension.D2 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dim_2d_option"),
                    )
                    ModeSelectCard(
                        title = "3D Orbit",
                        subtitle = "Perspective Mesh",
                        icon = Icons.Rounded.ViewInAr,
                        selected = dimension == Dimension.D3,
                        accent = QuantumCyan,
                        onClick = { dimension = Dimension.D3 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dim_3d_option"),
                    )
                }

                Text(
                    text = "TARGET PLATFORM",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TargetPlatform.entries) { plat ->
                        FilterChip(
                            selected = targetPlatform == plat,
                            onClick = { targetPlatform = plat },
                            label = { Text(plat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = QuantumCyan.copy(0.2f),
                                selectedLabelColor = QuantumCyan,
                                containerColor = StudioCard,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }

                Text(
                    text = "ACCENT COLOR",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StudioColorSwatches) { hex ->
                        val color = parseHexColor(hex)
                        val selected = hex.equals(accentHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else StudioBorder,
                                    shape = CircleShape,
                                )
                                .clickable { accentHex = hex },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected color",
                                    tint = VoidBlack,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        onCreate(name, description, type, dimension, targetPlatform, accentHex)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = parseHexColor(accentHex),
                        contentColor = VoidBlack,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_create_project_button"),
                ) {
                    Text(
                        text = "Launch Studio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSelectCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = if (selected) accent.copy(alpha = 0.14f) else StudioCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) accent else StudioBorder),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else TextSecondary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
