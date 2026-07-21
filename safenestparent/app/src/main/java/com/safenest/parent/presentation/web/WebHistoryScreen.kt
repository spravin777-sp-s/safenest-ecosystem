package com.safenest.parent.presentation.web

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.WebHistory
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebHistoryScreen(
  viewModel: WebHistoryViewModel = hiltViewModel()
) {
  val webHistory by viewModel.webHistory.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  var selectedFilter by remember { mutableStateOf("all") }
  var searchQuery by remember { mutableStateOf("") }

  val filters = listOf("all", "chrome", "firefox", "samsung")
  val filteredHistory = webHistory.filter { entry ->
    val matchesFilter = selectedFilter == "all" || entry.browser.contains(selectedFilter, true)
    val matchesSearch = searchQuery.isEmpty() ||
      entry.domain.contains(searchQuery, true) ||
      entry.url.contains(searchQuery, true) ||
      entry.title.contains(searchQuery, true)
    matchesFilter && matchesSearch
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Custom transparent header – no solid color layer
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Web History", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("${filteredHistory.size} sites visited", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search websites...") },
      leadingIcon = { Icon(Icons.Default.Search, "Search") },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, "Clear") }
        }
      },
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
      singleLine = true,
      shape = RoundedCornerShape(16.dp)
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filters.forEach { filter ->
        FilterChip(
          selected = selectedFilter == filter,
          onClick = { selectedFilter = filter },
          label = { Text(filter.replaceFirstChar { it.uppercase() }) }
        )
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when {
        isLoading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BluePrimary)
          }
        }
        filteredHistory.isEmpty() -> {
          EmptyState(
            icon = Icons.Default.Language,
            title = "No web history",
            subtitle = "Websites visited will appear here"
          )
        }
        else -> {
          LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(filteredHistory, key = { it.id }) { entry ->
              WebHistoryCard(entry = entry)
            }
          }
        }
      }
    }
  }
}

@Composable
fun WebHistoryCard(entry: WebHistory) {
  val format = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

  GlassCard(padding = 14.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(TealInfo.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Text("🌐", fontSize = 18.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            entry.domain,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          if (entry.isBlocked) {
            Box(
              modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(6.dp)).background(RedDanger.copy(alpha = 0.15f)).padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text("BLOCKED", style = MaterialTheme.typography.labelSmall, color = RedDanger, fontWeight = FontWeight.Bold)
            }
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          entry.title.ifEmpty { entry.url },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row {
            Text(entry.category, style = MaterialTheme.typography.labelSmall, color = TealInfo)
            Spacer(modifier = Modifier.width(8.dp))
            Text(entry.browser, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
          }
          Text(format.format(Date(entry.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
      }
    }
  }
}
