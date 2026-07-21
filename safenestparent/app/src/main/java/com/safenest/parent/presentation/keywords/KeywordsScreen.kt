package com.safenest.parent.presentation.keywords

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeywordsScreen(
  viewModel: KeywordsViewModel = hiltViewModel()
) {
  val keywords by viewModel.keywords.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  var showAddDialog by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(BluePrimary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) { Text("🔑", fontSize = 22.sp) }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text("Keyword Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("${keywords.size} custom keywords", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      IconButton(onClick = { showAddDialog = true }) {
        Icon(Icons.Default.Add, "Add Keyword")
      }
    }

    GlassCard(
      modifier = Modifier.padding(16.dp),
      padding = 16.dp
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Warning, "Info", tint = OrangeWarning, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text("Keyword Detection", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
          Text(
            "Messages containing these keywords will trigger alerts",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    when {
      isLoading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = BluePrimary)
        }
      }
      keywords.isEmpty() -> {
        EmptyState(
          icon = Icons.Default.Warning,
          title = "No custom keywords",
          subtitle = "Add keywords to monitor for in your child's messages"
        )
      }
      else -> {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(keywords, key = { "${it["word"]}_${it["category"]}" }) { keyword ->
            KeywordCard(
              word = keyword["word"] ?: "",
              category = keyword["category"] ?: "",
              severity = keyword["severity"] ?: "warning",
              onRemove = { viewModel.removeKeyword(keyword) }
            )
          }
        }
      }
    }
  }

  if (showAddDialog) {
    AddKeywordDialog(
      onAdd = { word, category, severity ->
        viewModel.addKeyword(word, category, severity)
        showAddDialog = false
      },
      onDismiss = { showAddDialog = false }
    )
  }
}

@Composable
fun KeywordCard(word: String, category: String, severity: String, onRemove: () -> Unit) {
  val severityColor = when (severity) {
    "critical" -> RedDanger
    "warning" -> OrangeWarning
    else -> BluePrimary
  }

  GlassCard(padding = 14.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
          .background(severityColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Text("🏷️")
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          word,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(category, style = MaterialTheme.typography.labelSmall, color = TealInfo)
          Text(severity.uppercase(), style = MaterialTheme.typography.labelSmall, color = severityColor)
        }
      }
      IconButton(onClick = onRemove) {
        Icon(Icons.Default.Delete, "Remove", tint = RedDanger, modifier = Modifier.size(20.dp))
      }
    }
  }
}

@Composable
fun AddKeywordDialog(
  onAdd: (String, String, String) -> Unit,
  onDismiss: () -> Unit
) {
  var word by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("custom") }
  var severity by remember { mutableStateOf("warning") }

  val categories = listOf("safety", "substances", "violence", "custom")
  val severities = listOf("critical", "warning", "info")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add Keyword") },
    text = {
      Column {
        OutlinedTextField(
          value = word,
          onValueChange = { word = it },
          label = { Text("Keyword") },
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        )

        Text("Category", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          categories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) }
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Severity", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          severities.forEach { sev ->
            FilterChip(
              selected = severity == sev,
              onClick = { severity = sev },
              label = { Text(sev) }
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onAdd(word, category, severity) },
        enabled = word.isNotBlank()
      ) {
        Text("Add")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    }
  )
}
