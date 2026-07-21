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
import com.safenest.child.core.data.local.entity.WebHistoryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import androidx.compose.ui.Alignment

@HiltViewModel
class WebHistoryViewModel @Inject constructor(
    private val db: SafeNestDatabase
) : ViewModel() {
    val items: StateFlow<List<WebHistoryEntity>> = db.webHistoryDao()
        .getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun WebHistoryViewerScreen(viewModel: WebHistoryViewModel) {
    val items by viewModel.items.collectAsState(initial = emptyList())
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No WebHistory found", color = PrimaryText)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(items) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Item ID: ${item.id}", color = PrimaryText)
                    }
                }
            }
        }
    }
}
