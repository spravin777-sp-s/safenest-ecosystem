package com.safenest.child.presentation.dataviewer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.SessionEntity
import com.safenest.child.ui.components.AnimatedListItem
import com.safenest.child.ui.components.EmptyLogsState
import com.safenest.child.ui.components.automatedSemantics
import com.safenest.child.ui.components.minimumTouchTarget
import com.safenest.child.ui.components.scalePressEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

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
            EmptyLogsState()
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            itemsIndexed(sessions, key = { _, session -> session.id }) { index, session ->
                AnimatedListItem(index = index) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .minimumTouchTarget()
                            .scalePressEffect()
                            .automatedSemantics(label = "App session ${session.packageName}", role = Role.Button),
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
}
