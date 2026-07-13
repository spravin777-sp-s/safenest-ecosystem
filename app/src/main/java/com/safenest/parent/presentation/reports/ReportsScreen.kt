package com.safenest.parent.presentation.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.DailyReport
import com.safenest.parent.presentation.activity.DateNavigator
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.LoadingSkeleton
import com.safenest.parent.utils.FormatUtils

@Composable
fun ReportsScreen(
  viewModel: ReportsViewModel = hiltViewModel()
) {
  val selectedDate by viewModel.selectedDate.collectAsState()
  val report by viewModel.report.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()

  Column(modifier = Modifier.fillMaxSize()) {
    DateNavigator(
      selectedDate = selectedDate,
      onDateSelected = viewModel::selectDate
    )

    if (isLoading) {
      LoadingSkeleton()
      return
    }

    if (report == null) {
      EmptyState(
        icon = Icons.Default.Assessment,
        title = "No Report Available",
        subtitle = "Reports are generated at the end of each day."
      )
      return
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        ReportSummaryCard(report!!)
      }

      item {
        AiSummaryCard(report!!.aiSummary)
      }

      if (report!!.recommendations.isNotEmpty()) {
        item {
          Text("Recommendations", style = MaterialTheme.typography.titleLarge)
        }
        item {
          RecommendationsCard(report!!.recommendations)
        }
      }
    }
  }
}

@Composable
fun ReportSummaryCard(report: DailyReport) {
    com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Daily Overview", style = MaterialTheme.typography.titleMedium, color = com.safenest.parent.ui.theme.BluePrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                com.safenest.parent.ui.components.WellnessGauge(score = report.wellnessScore)
            }
            Divider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outline)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Screen Time", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Text(FormatUtils.formatDuration(report.totalScreenSeconds), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Messages", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Text("${report.totalMessages}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Alerts Generated", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Text("${report.totalAlerts}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
}

@Composable
fun AiSummaryCard(summary: String) {
    com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(Icons.Default.Lightbulb, contentDescription = "AI Insight", tint = com.safenest.parent.ui.theme.PurpleAI)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI Insight", style = MaterialTheme.typography.titleMedium, color = com.safenest.parent.ui.theme.PurpleAI)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(summary.ifEmpty { "Everything looks normal today." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
fun RecommendationsCard(recommendations: List<Map<String, String>>) {
    com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            recommendations.forEachIndexed { index, rec ->
                Text("• ${rec["text"] ?: ""}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                if (index < recommendations.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}