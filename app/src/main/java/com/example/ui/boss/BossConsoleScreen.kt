package com.example.ui.boss

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.data.PlatformExporter
import com.example.data.ProjectRepository
import com.example.data.QuantumProject
import com.example.data.UiState
import com.example.data.UserProfile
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
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BossViewModel(
    private val repository: ProjectRepository,
) : ViewModel() {

    val usersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsersForBoss()
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("BossVM", "Failed to load users", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load users."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    private val _selectedUserProjects = MutableStateFlow<Pair<String, List<QuantumProject>>?>(null)
    val selectedUserProjects: StateFlow<Pair<String, List<QuantumProject>>?> = _selectedUserProjects.asStateFlow()

    private val _loadingProjectsFor = MutableStateFlow<String?>(null)
    val loadingProjectsFor: StateFlow<String?> = _loadingProjectsFor.asStateFlow()

    fun toggleInspectUser(user: UserProfile) {
        if (_selectedUserProjects.value?.first == user.userId) {
            _selectedUserProjects.value = null
            return
        }
        viewModelScope.launch {
            _loadingProjectsFor.value = user.userId
            val result = repository.getProjectsForUserAsBoss(user.userId)
            _loadingProjectsFor.value = null
            result.onSuccess { list ->
                _selectedUserProjects.value = user.userId to list
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BossConsoleScreen(
    viewModel: BossViewModel,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val selectedUserProjects by viewModel.selectedUserProjects.collectAsStateWithLifecycle()
    val loadingProjectsFor by viewModel.loadingProjectsFor.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = VoidBlack,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepSlate,
                    titleContentColor = TextPrimary,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("boss_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AdminPanelSettings, null, tint = QuantumAmber, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Boss Console", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Text(
                            "Boss ${PlatformExporter.BOSS_NAME} • ${PlatformExporter.BOSS_EMAIL}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val state = usersState) {
                is UiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = QuantumAmber)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            color = QuantumMagenta.copy(0.14f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, QuantumMagenta.copy(0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, "Error", tint = QuantumMagenta)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(state.message, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val users = state.data
                    val totalProjects = users.sumOf { it.projectCount }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatCard(
                                label = "Registered Users",
                                value = "${users.size}",
                                accent = QuantumCyan,
                                icon = Icons.Rounded.Groups,
                                modifier = Modifier.weight(1f),
                            )
                            StatCard(
                                label = "Total Builds",
                                value = "$totalProjects",
                                accent = QuantumAmber,
                                icon = Icons.Rounded.FolderOpen,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    item {
                        Text(
                            text = "SAVED CREATORS DIRECTORY",
                            style = MaterialTheme.typography.labelMedium,
                            color = QuantumAmber,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }

                    if (users.isEmpty()) {
                        item {
                            Surface(
                                color = StudioSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "No users registered yet. Everyone who signs up with Google will appear here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(20.dp),
                                )
                            }
                        }
                    } else {
                        items(users, key = { it.userId }) { user ->
                            val isExpanded = selectedUserProjects?.first == user.userId
                            val projects = if (isExpanded) selectedUserProjects?.second.orEmpty() else emptyList()
                            val isLoading = loadingProjectsFor == user.userId

                            Surface(
                                onClick = { viewModel.toggleInspectUser(user) },
                                color = StudioCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isExpanded) QuantumAmber else StudioBorder,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = QuantumCyan.copy(0.15f),
                                            shape = CircleShape,
                                            modifier = Modifier.size(42.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Person, null, tint = QuantumCyan)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = user.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = user.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "${user.projectCount} projects",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = QuantumEmerald,
                                                )
                                                Text(
                                                    text = "Target: ${user.platformEnum.badge}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = QuantumAmber,
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                val mail = Intent(Intent.ACTION_SENDTO).apply {
                                                    data = Uri.parse("mailto:${user.email}")
                                                    putExtra(Intent.EXTRA_SUBJECT, "Quantumania Studio — Boss M Asif")
                                                }
                                                runCatching { context.startActivity(mail) }
                                            },
                                        ) {
                                            Icon(Icons.Rounded.Email, "Email user", tint = QuantumCyan)
                                        }
                                    }

                                    if (isLoading) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = QuantumAmber,
                                            strokeWidth = 2.dp,
                                        )
                                    } else if (isExpanded) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            color = DeepSlate,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = "PROJECTS (${projects.size})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = QuantumCyan,
                                                )
                                                if (projects.isEmpty()) {
                                                    Text(
                                                        "No saved projects yet.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary,
                                                    )
                                                } else {
                                                    projects.forEach { proj ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                        ) {
                                                            Text(
                                                                text = proj.name,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = TextPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f),
                                                            )
                                                            Text(
                                                                text = "${proj.dimensionEnum.badge} • ${proj.platformEnum.badge}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = QuantumAmber,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = StudioCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(0.45f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
