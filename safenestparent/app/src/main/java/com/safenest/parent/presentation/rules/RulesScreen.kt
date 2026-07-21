package com.safenest.parent.presentation.rules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.utils.FormatUtils

@Composable
fun RulesScreen(
  viewModel: RulesViewModel = hiltViewModel()
) {
  val rules by viewModel.screenTimeRules.collectAsState()

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item { Text("Screen Time Rules", style = MaterialTheme.typography.titleLarge) }

    item {
      RuleCard(
        title = "Daily Limit",
        description = rules?.dailyLimitSeconds?.let { FormatUtils.formatDuration(it) } ?: "Not set",
        icon = Icons.Default.Timer,
        onClick = { /* Open picker dialog */ }
      )
    }

    item {
      RuleCard(
        title = "Bedtime Mode",
        description = if (rules?.bedtimeEnabled == true) "${rules?.bedtimeStart} to ${rules?.bedtimeEnd}" else "Disabled",
        icon = Icons.Default.Schedule,
        onClick = { /* Open bedtime settings */ }
      )
    }

    item { Text("Web Filtering", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp)) }

    item {
      RuleCard(
        title = "Blocked Websites",
        description = "Manage restricted domains",
        icon = Icons.Default.Block,
        onClick = { /* Open blocked domains */ }
      )
    }
  }
}

@Composable
fun RuleCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    com.safenest.parent.ui.components.GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        padding = 16.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = com.safenest.parent.ui.theme.BluePrimary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}