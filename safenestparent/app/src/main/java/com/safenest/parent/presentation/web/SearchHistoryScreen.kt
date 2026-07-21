package com.safenest.parent.presentation.web

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.SearchEntry
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHistoryScreen(
  viewModel: SearchHistoryViewModel = hiltViewModel()
) {
  val searches by viewModel.searches.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  var selectedPlatform by remember { mutableStateOf("all") }

  val platforms = listOf("all", "google", "youtube")
  val filteredSearches = searches.filter { entry ->
    selectedPlatform == "all" || entry.platform.equals(selectedPlatform, true)
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(BluePrimary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) { Text("🔍", fontSize = 22.sp) }
      Spacer(Modifier.width(12.dp))
      Column {
        Text("Search History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("${filteredSearches.size} searches", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      platforms.forEach { platform ->
        FilterChip(
          selected = selectedPlatform == platform,
          onClick = { selectedPlatform = platform },
          label = { Text(platform.replaceFirstChar { it.uppercase() }) }
        )
      }
    }

    when {
      isLoading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = BluePrimary)
        }
      }
      filteredSearches.isEmpty() -> {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          EmptyState(
            icon = Icons.Default.Search,
            title = "No searches",
            subtitle = "Search queries from child's browser will appear here"
          )
        }
      }
      else -> {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(filteredSearches, key = { it.id }) { entry ->
              SearchEntryCard(entry = entry)
            }
          }
        }
      }
    }
  }
}

@Composable
fun SearchEntryCard(entry: SearchEntry) {
  val format = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

  GlassCard(padding = 14.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
          .background(if (entry.isFlagged) OrangeWarning.copy(alpha = 0.15f) else BluePrimary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        if (entry.isFlagged) {
          Icon(Icons.Default.Warning, "Flagged", tint = OrangeWarning, modifier = Modifier.size(20.dp))
        } else {
          Text("🔍", fontSize = 18.sp)
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          entry.query,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            entry.platform.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = TealInfo
          )
          Text(
            format.format(Date(entry.timestamp)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
          )
        }
        if (entry.isFlagged) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            "⚠️ Flagged: ${entry.flagReason}",
            style = MaterialTheme.typography.labelSmall,
            color = OrangeWarning
          )
        }
      }
    }
  }
}
