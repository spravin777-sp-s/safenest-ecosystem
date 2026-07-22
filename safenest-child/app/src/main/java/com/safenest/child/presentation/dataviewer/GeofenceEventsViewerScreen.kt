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
import com.safenest.child.core.data.local.entity.GeofenceEventEntity
import com.safenest.child.ui.components.AnimatedListItem
import com.safenest.child.ui.components.EmptyGeofencesState
import com.safenest.child.ui.components.automatedSemantics
import com.safenest.child.ui.components.minimumTouchTarget
import com.safenest.child.ui.components.scalePressEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class GeofenceEventsViewModel @Inject constructor(
    private val db: SafeNestDatabase
) : ViewModel() {
    val items: StateFlow<List<GeofenceEventEntity>> = db.geofenceEventDao()
        .getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun GeofenceEventsViewerScreen(viewModel: GeofenceEventsViewModel) {
    val items by viewModel.items.collectAsState(initial = emptyList())
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyGeofencesState()
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                AnimatedListItem(index = index) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .minimumTouchTarget()
                            .scalePressEffect()
                            .automatedSemantics(label = "Geofence event record ${item.id}", role = Role.Button),
                        colors = CardDefaults.cardColors(containerColor = GlassCard)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Geofence Event Record: ${item.id}", color = PrimaryText)
                        }
                    }
                }
            }
        }
    }
}
