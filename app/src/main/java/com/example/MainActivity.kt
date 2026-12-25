package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.PlatformExporter
import com.example.data.ProjectRepository
import com.example.data.QuantumProject
import com.example.ui.boss.BossConsoleScreen
import com.example.ui.boss.BossViewModel
import com.example.ui.hub.HubScreen
import com.example.ui.hub.HubViewModel
import com.example.ui.studio.StudioScreen
import com.example.ui.studio.StudioViewModel
import com.example.ui.theme.QuantumaniaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuantumaniaTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        key(user.uid) {
            QuantumaniaWorkspace(
                firebaseUser = user,
            )
        }
    }
}

@Composable
private fun QuantumaniaWorkspace(
    firebaseUser: FirebaseUser,
) {
    val currentUserId = firebaseUser.uid
    val userDisplayName = firebaseUser.displayName ?: firebaseUser.email
    val isBoss = firebaseUser.email.equals(PlatformExporter.BOSS_EMAIL, ignoreCase = true)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Sync signed-in Google user profile to Firestore so Boss M Asif can view all registered creators
    LaunchedEffect(currentUserId) {
        val dbId = context.applicationContext.getString(R.string.firestore_database_id)
        val repo = ProjectRepository(FirebaseFirestore.getInstance(dbId))
        repo.syncUserProfile(firebaseUser)
    }

    var activeProject by remember { mutableStateOf<QuantumProject?>(null) }
    var showBossConsole by remember { mutableStateOf(false) }

    val hubViewModel: HubViewModel = viewModel(
        key = "hub_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                HubViewModel(ProjectRepository(db), currentUserId)
            }
        },
    )

    val opening = activeProject
    when {
        showBossConsole && isBoss -> {
            val bossViewModel: BossViewModel = viewModel(
                key = "boss_$currentUserId",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        BossViewModel(ProjectRepository(db))
                    }
                },
            )
            BossConsoleScreen(
                viewModel = bossViewModel,
                onBack = { showBossConsole = false },
            )
        }
        opening == null -> {
            HubScreen(
                viewModel = hubViewModel,
                userDisplayName = userDisplayName,
                isBoss = isBoss,
                onOpenProject = { proj -> activeProject = proj },
                onOpenBossConsole = { showBossConsole = true },
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                },
            )
        }
        else -> {
            key(opening.id.ifBlank { opening.name }) {
                val studioViewModel: StudioViewModel = viewModel(
                    key = "studio_${currentUserId}_${opening.id}",
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            StudioViewModel(ProjectRepository(db), opening)
                        }
                    },
                )
                StudioScreen(
                    viewModel = studioViewModel,
                    onBackToHub = { activeProject = null },
                )
            }
        }
    }
}
