package com.safenest.parent.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safenest.parent.data.model.schedule.MonitoringRecord
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecordsListFragment(
    records: List<MonitoringRecord>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(records) { record ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(record.startedAt))
                    Text("Date: $dateStr", style = MaterialTheme.typography.titleSmall)
                    Text("Status: ${record.status.name}")
                    Text("Duration: ${record.durationMs / 1000}s")
                    if (record.errorMessage.isNotEmpty()) {
                        Text("Error: ${record.errorMessage}", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
