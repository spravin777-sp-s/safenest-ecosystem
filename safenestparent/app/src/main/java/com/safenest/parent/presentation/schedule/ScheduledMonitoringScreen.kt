package com.safenest.parent.presentation.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.model.schedule.MonitoringType
import com.safenest.parent.ui.components.LiquidGlassWrapper
import com.safenest.parent.ui.schedule.ScheduleConfigFragment
import com.safenest.parent.ui.schedule.ScheduleOverviewFragment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledMonitoringScreen(
    viewModel: ScheduledMonitoringViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val schedules by viewModel.schedules.collectAsState()
    var selectedFeature by remember { mutableStateOf<MonitoringType?>(null) }

    LiquidGlassWrapper {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (selectedFeature == null) "Scheduled Monitoring" else selectedFeature!!.displayName) },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (selectedFeature != null) {
                                selectedFeature = null
                            } else {
                                onNavigateBack()
                            }
                        }) {
                            Icon(Icons.Default.ArrowBack, "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    )
                )
            },
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (selectedFeature == null) {
                    ScheduleOverviewFragment(
                        schedules = schedules,
                        onToggle = { schedule, isEnabled ->
                            viewModel.saveSchedule(schedule.copy(enabled = isEnabled))
                        },
                        onConfigure = { type ->
                            selectedFeature = type
                        }
                    )
                } else {
                    ScheduleConfigFragment(
                        viewModel = viewModel,
                        type = selectedFeature!!,
                        onBack = { selectedFeature = null }
                    )
                }
            }
        }
    }
}
