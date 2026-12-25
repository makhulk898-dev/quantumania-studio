package com.example.ui.hub

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Dimension
import com.example.data.ProjectRepository
import com.example.data.ProjectTemplate
import com.example.data.ProjectType
import com.example.data.QuantumProject
import com.example.data.StarterTemplates
import com.example.data.TargetPlatform
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ProjectFilter(val label: String) {
    ALL("All"),
    GAME_2D("2D Games"),
    GAME_3D("3D Games"),
    SOFTWARE("Software"),
}

class HubViewModel(
    private val repository: ProjectRepository,
    private val currentUserId: String,
) : ViewModel() {

    private var lastSyncedCount: Long = -1L

    val projectsState: StateFlow<UiState<List<QuantumProject>>> =
        repository.observeProjects(currentUserId)
            .onEach { list ->
                val count = list.size.toLong()
                if (count != lastSyncedCount) {
                    lastSyncedCount = count
                    viewModelScope.launch {
                        repository.updateUserProjectCount(currentUserId, count)
                    }
                }
            }
            .map<List<QuantumProject>, UiState<List<QuantumProject>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing projects", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to sync projects."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    private val _selectedFilter = MutableStateFlow(ProjectFilter.ALL)
    val selectedFilter: StateFlow<ProjectFilter> = _selectedFilter.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setFilter(filter: ProjectFilter) {
        _selectedFilter.value = filter
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun createFromTemplate(template: ProjectTemplate, onCreated: (QuantumProject) -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.createProject(template.builder())
            _busy.value = false
            result.onSuccess { created ->
                onCreated(created)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not create project."
            }
        }
    }

    fun createBlankProject(
        name: String,
        description: String,
        type: ProjectType,
        dimension: Dimension,
        targetPlatform: TargetPlatform,
        accentHex: String,
        onCreated: (QuantumProject) -> Unit,
    ) {
        viewModelScope.launch {
            _busy.value = true
            val draft = StarterTemplates.createBlank(name, description, type, dimension, accentHex, targetPlatform)
            val result = repository.createProject(draft)
            _busy.value = false
            result.onSuccess { created ->
                onCreated(created)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not create project."
            }
        }
    }

    fun duplicateProject(project: QuantumProject) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.duplicateProject(project)
            _busy.value = false
            result.onSuccess {
                _statusMessage.value = "Duplicated '${project.name}'"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not duplicate project."
            }
        }
    }

    fun deleteProject(project: QuantumProject) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.deleteProject(project.id)
            _busy.value = false
            result.onSuccess {
                _statusMessage.value = "Deleted '${project.name}'"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not delete project."
            }
        }
    }

    private companion object {
        const val TAG = "HubVM"
    }
}
