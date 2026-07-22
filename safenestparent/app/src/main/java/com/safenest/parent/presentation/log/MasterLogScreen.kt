package com.safenest.parent.presentation.log

import androidx.compose.animation.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.remote.MasterLogEntry
import com.safenest.parent.ui.components.*
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterLogScreen(
  viewModel: LogViewModel = hiltViewModel()
) {
  val filteredLogs by viewModel.filteredLogs.collectAsState()
  val selectedCategory by viewModel.selectedCategory.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  val logStats by viewModel.logStats.collectAsState()
  val selectedDate by viewModel.selectedDate.collectAsState()
  val criticalCount by viewModel.criticalCount.collectAsState()

  // Collapsing scroll behavior: large title collapses as user scrolls
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      LargeTopAppBar(
        title = {
          Column {
            Text(
              "Master Logs",
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            AnimatedVisibility(visible = scrollBehavior.state.collapsedFraction < 0.5f) {
              Text(
                "${filteredLogs.size} events${if (criticalCount > 0) " • $criticalCount critical" else ""}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.largeTopAppBarColors(
          containerColor = Color.Transparent,
          scrolledContainerColor = Color.Transparent
        )
      )
    },
    containerColor = Color.Transparent
  ) { innerPadding ->

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

      // Date picker
      item {
        com.safenest.parent.presentation.activity.DateNavigator(
          selectedDate = selectedDate,
          onDateSelected = viewModel::selectDate
        )
      }

      // Stats summary
      item {
        GlassCard(padding = 16.dp) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            StatPill("Total", "${filteredLogs.size}", BluePrimary)
            StatPill("Critical", "$criticalCount", RedDanger)
            StatPill("Location", "${logStats["location"] ?: 0}", GreenSuccess)
            StatPill("Messages", "${logStats["messages"] ?: 0}", BluePrimary)
            StatPill("Alerts", "${logStats["alerts"] ?: 0}", OrangeWarning)
          }
        }
      }

      // Search bar
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { viewModel.updateSearch(it) },
          placeholder = { Text("Search logs...") },
          leadingIcon = { Icon(Icons.Default.Search, "Search") },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { viewModel.updateSearch("") }) {
                Icon(Icons.Default.Clear, "Clear")
              }
            }
          },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = MaterialTheme.shapes.large
        )
      }

      // Category filter chips
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CategoryChip("all", "All", SecondaryText, selectedCategory) { viewModel.selectCategory("all") }
          CategoryChip("location", "📍 Location", GreenSuccess, selectedCategory) { viewModel.selectCategory("location") }
          CategoryChip("messages", "💬 Messages", BluePrimary, selectedCategory) { viewModel.selectCategory("messages") }
          CategoryChip("calls", "📞 Calls", IndigoAnalytics, selectedCategory) { viewModel.selectCategory("calls") }
          CategoryChip("apps", "📱 Apps", PurpleAI, selectedCategory) { viewModel.selectCategory("apps") }
          CategoryChip("web", "🌐 Web", TealInfo, selectedCategory) { viewModel.selectCategory("web") }
          CategoryChip("device", "⚙️ Device", OrangeWarning, selectedCategory) { viewModel.selectCategory("device") }
          CategoryChip("alerts", "🔔 Alerts", RedDanger, selectedCategory) { viewModel.selectCategory("alerts") }
          CategoryChip("sos", "🚨 SOS", RedDanger, selectedCategory) { viewModel.selectCategory("sos") }
        }
      }

      // Loading / Empty
      if (isLoading) {
        item {
          Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BluePrimary)
          }
        }
      } else if (filteredLogs.isEmpty()) {
        item {
          EmptyLogsState(
            onRefresh = { viewModel.selectDate(selectedDate) }
          )
        }
      } else {
        itemsIndexed(filteredLogs, key = { _, entry -> entry.id }) { index, entry ->
          AnimatedListItem(index = index) {
            GlassLogEntry(
              category = entry.category,
              title = entry.title,
              description = entry.description,
              severity = entry.severity,
              timestamp = formatTimestamp(entry.timestamp),
              sourceApp = entry.sourceApp
            )
          }
        }
      }

      // Bottom padding
      item { Spacer(Modifier.height(80.dp)) }
    }
  }
}

@Composable
fun CategoryChip(
  category: String,
  label: String,
  color: Color,
  selectedCategory: String,
  onClick: () -> Unit
) {
  val isSelected = selectedCategory == category
  FilterChip(
    selected = isSelected,
    onClick = onClick,
    label = { Text(label) },
    modifier = Modifier
      .minimumTouchTarget()
      .scalePressEffect(onClick = onClick)
      .automatedSemantics(label = "Filter by $label", role = androidx.compose.ui.semantics.Role.Tab),
    colors = FilterChipDefaults.filterChipColors(
      selectedContainerColor = color.copy(alpha = 0.2f),
      selectedLabelColor = color
    )
  )
}

@Composable
fun StatPill(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = color
    )
    Text(
      label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

private fun formatTimestamp(timestamp: Long): String {
  if (timestamp == 0L) return ""
  val now = System.currentTimeMillis()
  val diff = now - timestamp

  return when {
    diff < 60_000 -> "Just now"
    diff < 3600_000 -> "${diff / 60_000}m ago"
    diff < 86400_000 -> "${diff / 3600_000}h ago"
    else -> {
      val format = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
      format.format(Date(timestamp))
    }
  }
}
