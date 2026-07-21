package com.safenest.child.presentation.dataviewer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.child.core.data.local.database.SafeNestDatabase
import com.safenest.child.core.data.local.entity.SessionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import androidx.compose.ui.Alignment

@HiltViewModel
class AppSessionsViewModel @Inject constructor(
    private val db: SafeNestDatabase
) : ViewModel() {
    val sessions: StateFlow<List<SessionEntity>> = db.sessionDao()
        .getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun AppSessionsViewerScreen(viewModel: AppSessionsViewModel) {
    val sessions by viewModel.sessions.collectAsState(initial = emptyList())
    if (sessions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No sessions found", color = PrimaryText)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(sessions) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = session.packageName, color = PrimaryText)
                        Text(text = "${session.durationSeconds}s", color = SecondaryText)
                    }
                }
            }
        }
    }
}
