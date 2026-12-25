package com.example.ui.hub

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Dimension
import com.example.data.PlatformExporter
import com.example.data.ProjectTemplate
import com.example.data.ProjectType
import com.example.data.QuantumProject
import com.example.data.StarterTemplates
import com.example.data.UiState
import com.example.ui.common.BossContactDialog
import com.example.ui.studio.PlatformExportDialog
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubScreen(
    viewModel: HubViewModel,
    userDisplayName: String?,
    isBoss: Boolean,
    onOpenProject: (QuantumProject) -> Unit,
    onOpenBossConsole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showBossDialog by remember { mutableStateOf(false) }
    var exportProject by remember { mutableStateOf<QuantumProject?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        containerColor = VoidBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VoidBlack,
                    titleContentColor = TextPrimary,
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = QuantumCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewInAr,
                                    contentDescription = null,
                                    tint = QuantumCyan,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.hub_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = userDisplayName?.takeIf { it.isNotBlank() }?.let { "Creator: $it" }
                                    ?: stringResource(R.string.hub_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(20.dp),
                            color = QuantumCyan,
                            strokeWidth = 2.dp,
                        )
                    }
                    if (isBoss) {
                        IconButton(
                            onClick = onOpenBossConsole,
                            modifier = Modifier.testTag("boss_console_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Boss Console",
                                tint = QuantumAmber,
                            )
                        }
                    }
                    IconButton(
                        onClick = { showBossDialog = true },
                        modifier = Modifier.testTag("about_boss_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Contact Boss M Asif",
                            tint = TextSecondary,
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.sign_out),
                            tint = TextSecondary,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = QuantumCyan,
                contentColor = VoidBlack,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.create_project), fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("new_project_fab"),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isWide = maxWidth >= 680.dp

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 980.dp)
                    .align(Alignment.TopCenter),
            ) {
                item {
                    HeroBannerCard(onCreateClick = { showCreateDialog = true })
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.templates_heading),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(StarterTemplates.all, key = { it.id }) { tpl ->
                                TemplateCard(
                                    template = tpl,
                                    enabled = !busy,
                                    onClick = {
                                        viewModel.createFromTemplate(tpl, onOpenProject)
                                    },
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.projects_heading),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProjectFilter.entries) { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { viewModel.setFilter(filter) },
                                    label = { Text(filter.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = QuantumCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = QuantumCyan,
                                        containerColor = StudioSurface,
                                        labelColor = TextSecondary,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selectedFilter == filter,
                                        borderColor = StudioBorder,
                                        selectedBorderColor = QuantumCyan,
                                    ),
                                    modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                when (val state = projectsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = QuantumCyan)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                color = QuantumMagenta.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, QuantumMagenta.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Rounded.ErrorOutline,
                                        contentDescription = "Error",
                                        tint = QuantumMagenta,
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filtered = state.data.filter { proj ->
                            when (selectedFilter) {
                                ProjectFilter.ALL -> true
                                ProjectFilter.GAME_2D -> proj.typeEnum == ProjectType.GAME && proj.dimensionEnum == Dimension.D2
                                ProjectFilter.GAME_3D -> proj.typeEnum == ProjectType.GAME && proj.dimensionEnum == Dimension.D3
                                ProjectFilter.SOFTWARE -> proj.typeEnum == ProjectType.SOFTWARE
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Surface(
                                    color = StudioSurface,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, StudioBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ViewInAr,
                                            contentDescription = null,
                                            tint = QuantumCyan,
                                            modifier = Modifier.size(42.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.empty_projects_title),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = stringResource(R.string.empty_projects_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        } else if (isWide) {
                            val chunked = filtered.chunked(2)
                            items(chunked) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowItems.forEach { proj ->
                                        ProjectCard(
                                            project = proj,
                                            onOpen = { onOpenProject(proj) },
                                            onDownload = { exportProject = proj },
                                            onDuplicate = { viewModel.duplicateProject(proj) },
                                            onShare = {
                                                val send = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_SUBJECT, "Quantumania Project: ${proj.name}")
                                                    putExtra(Intent.EXTRA_TEXT, proj.toShareableSpec())
                                                }
                                                context.startActivity(Intent.createChooser(send, "Share Project Spec"))
                                            },
                                            onDelete = { viewModel.deleteProject(proj) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { proj ->
                                ProjectCard(
                                    project = proj,
                                    onOpen = { onOpenProject(proj) },
                                    onDownload = { exportProject = proj },
                                    onDuplicate = { viewModel.duplicateProject(proj) },
                                    onShare = {
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Quantumania Project: ${proj.name}")
                                            putExtra(Intent.EXTRA_TEXT, proj.toShareableSpec())
                                        }
                                        context.startActivity(Intent.createChooser(send, "Share Project Spec"))
                                    },
                                    onDelete = { viewModel.deleteProject(proj) },
                                )
                            }
                        }
                    }
                }
                item {
                    Surface(
                        onClick = { showBossDialog = true },
                        color = StudioSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Studio Boss: ${PlatformExporter.BOSS_NAME}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = QuantumAmber,
                                )
                                Text(
                                    text = "Contact: ${PlatformExporter.BOSS_EMAIL} • Android, PC, Linux, Web",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Boss contact",
                                tint = QuantumAmber,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, desc, type, dim, targetPlat, accent ->
                showCreateDialog = false
                viewModel.createBlankProject(name, desc, type, dim, targetPlat, accent, onOpenProject)
            },
        )
    }

    if (showBossDialog) {
        BossContactDialog(onDismiss = { showBossDialog = false })
    }

    exportProject?.let { proj ->
        PlatformExportDialog(
            project = proj,
            onSelectPlatform = { plat ->
                exportProject = proj.copy(targetPlatform = plat.name)
            },
            onDismiss = { exportProject = null },
        )
    }
}

@Composable
private fun HeroBannerCard(onCreateClick: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero)
    } else null

    Surface(
        onClick = onCreateClick,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, StudioBorder),
        color = DeepSlate,
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_studio_hero,
                contentDescription = "Quantumania workspace banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to VoidBlack.copy(alpha = 0.92f),
                            0.6f to VoidBlack.copy(alpha = 0.62f),
                            1f to VoidBlack.copy(alpha = 0.18f),
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    color = QuantumCyan.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "2D + 3D STUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = QuantumCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Build Games &\nInteractive Software",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap to launch a custom 2D/3D canvas",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: ProjectTemplate,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val accent = parseHexColor(template.accentHex)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(template.thumbnailRes)
    } else null

    Surface(
        onClick = onClick,
        enabled = enabled,
        color = StudioCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier
            .width(196.dp)
            .testTag("template_${template.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
            ) {
                AsyncImage(
                    model = template.thumbnailRes,
                    contentDescription = template.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.45f to Color.Transparent,
                                1f to VoidBlack.copy(alpha = 0.85f),
                            )
                        ),
                )
                Surface(
                    color = VoidBlack.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = template.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = template.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ProjectCard(
    project: QuantumProject,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onDuplicate: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = parseHexColor(project.accentColorHex)
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onOpen,
        color = StudioCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (project.typeEnum == ProjectType.GAME) {
                                Icons.Rounded.SportsEsports
                            } else {
                                Icons.Rounded.AutoAwesomeMosaic
                            },
                            contentDescription = project.typeEnum.label,
                            tint = accent,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "${project.dimensionEnum.badge} ${project.typeEnum.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (project.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = project.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricChip("${project.nodes.size} nodes", QuantumCyan)
                        MetricChip("${project.widgets.size} UI", QuantumAmber)
                        MetricChip("${project.rules.size} rules", QuantumEmerald)
                        MetricChip(project.platformEnum.badge, TextSecondary)
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Project options",
                            tint = TextSecondary,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = StudioSurface,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Download", color = QuantumEmerald) },
                            leadingIcon = { Icon(Icons.Rounded.Download, null, tint = QuantumEmerald) },
                            onClick = {
                                menuExpanded = false
                                onDownload()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Duplicate", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, tint = QuantumCyan) },
                            onClick = {
                                menuExpanded = false
                                onDuplicate()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Share Spec", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Share, null, tint = QuantumAmber) },
                            onClick = {
                                menuExpanded = false
                                onShare()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = QuantumMagenta) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = QuantumMagenta) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = StudioBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDownload,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, QuantumEmerald.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("download_project_${project.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onOpen,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_project_${project.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Studio", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun MetricChip(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}
