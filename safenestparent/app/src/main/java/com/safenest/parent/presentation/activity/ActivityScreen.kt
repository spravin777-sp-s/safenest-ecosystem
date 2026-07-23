package com.safenest.parent.presentation.activity

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.ui.theme.BluePrimary
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.safenest.parent.data.models.UsageDaily
import com.safenest.parent.presentation.models.HourlyUsage
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.ErrorRetry
import com.safenest.parent.ui.components.LoadingSkeleton
import com.safenest.parent.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityScreen(
  viewModel: ActivityViewModel = hiltViewModel()
) {
  val selectedDate by viewModel.selectedDate.collectAsState()
  val hourlyData by viewModel.hourlyData.collectAsState()
  val weeklyHeatmapData by viewModel.weeklyHeatmapData.collectAsState()
  val appUsageList by viewModel.appUsageList.collectAsState()
  val totalSeconds by viewModel.totalScreenSeconds.collectAsState()
  val websites by viewModel.websites.collectAsState()
  val searches by viewModel.searches.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  val error by viewModel.error.collectAsState()
  val screenTimeRules by viewModel.screenTimeRules.collectAsState()
  val webFilterRules by viewModel.webFilterRules.collectAsState()

  var selectedTab by remember { mutableStateOf(0) }
  val tabs = listOf("Overview", "Apps", "Websites", "Searches")

  Column(modifier = Modifier.fillMaxSize()) {
    // Date picker
    DateNavigator(
      selectedDate = selectedDate,
      onDateSelected = viewModel::selectDate
    )

    // Total screen time header
    if (totalSeconds > 0) {
      Text(
        text = FormatUtils.formatDuration(totalSeconds),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
      )
    }

    // Tab row
    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      edgePadding = 16.dp,
      containerColor = Color.Transparent,
      contentColor = BluePrimary,
      divider = {} // Remove default divider
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = { 
            Text(
              title,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
              color = if (selectedTab == index) BluePrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        )
      }
    }

    when {
      isLoading -> LoadingSkeleton()
      error != null -> ErrorRetry(message = error!!, onRetry = { viewModel.selectDate(selectedDate) })
      else -> {
        AnimatedContent(
          targetState = selectedTab,
          transitionSpec = {
            if (targetState > initialState) {
              (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
            } else {
              (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
            }
          },
          label = "activity_tab_animation",
          modifier = Modifier.fillMaxSize()
        ) { targetTab ->
          when (targetTab) {
            0 -> OverviewTab(hourlyData = hourlyData, weeklyData = weeklyHeatmapData)
            1 -> AppUsageTab(
                    apps = appUsageList, 
                    totalSeconds = totalSeconds,
                    rules = screenTimeRules,
                    onSetLimit = viewModel::setAppLimit,
                    onUpdateRules = viewModel::updateScreenTimeRules
                 )
            2 -> WebHistoryTab(
                    websites = websites,
                    rules = webFilterRules,
                    onUpdateRules = viewModel::updateWebFilterRules
                 )
            3 -> SearchesTab(searches = searches)
          }
        }
      }
    }
  }
}

@Composable
fun DateNavigator(selectedDate: Long, onDateSelected: (Long) -> Unit) {
    val formatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onDateSelected(selectedDate - 86400000L) }) {
            Icon(Icons.Default.ChevronLeft, "Previous Day")
        }
        Text(formatter.format(Date(selectedDate)), style = MaterialTheme.typography.titleMedium)
        IconButton(
            onClick = { onDateSelected(selectedDate + 86400000L) },
            enabled = selectedDate < System.currentTimeMillis() - 86400000L
        ) {
            Icon(Icons.Default.ChevronRight, "Next Day")
        }
    }
}

@Composable
fun OverviewTab(hourlyData: List<HourlyUsage>, weeklyData: Array<IntArray>) {
  LazyColumn(modifier = Modifier.fillMaxSize()) {
    item {
      Text(
        text = "Weekly Activity Pattern",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
      )
      com.safenest.parent.ui.components.GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        padding = 16.dp
      ) {
        com.safenest.parent.ui.components.UsageHeatmap(
          data = weeklyData,
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
        )
      }
    }
    
    item {
      Text(
        text = "Today's Usage",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
      )
      val isDark = androidx.compose.foundation.isSystemInDarkTheme()
      com.safenest.parent.ui.components.GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp),
        padding = 0.dp
      ) {
        AndroidView(
          factory = { context ->
            BarChart(context).apply {
              description.isEnabled = false
              setDrawGridBackground(false)
              setTouchEnabled(true)
              isDragEnabled = true
              setScaleEnabled(true)
              setScaleYEnabled(false)
              setPinchZoom(false)
              axisRight.isEnabled = false
              xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                valueFormatter = object : ValueFormatter() {
                  override fun getFormattedValue(value: Float): String {
                    return when (value.toInt()) {
                      0 -> "12A"; 6 -> "6A"; 12 -> "12P"; 18 -> "6P"; 23 -> "11P"
                      else -> ""
                    }
                  }
                }
              }
              axisLeft.apply {
                axisMinimum = 0f
                granularity = 15f
                valueFormatter = object : ValueFormatter() {
                  override fun getFormattedValue(value: Float) = "${value.toInt()}m"
                }
              }
              animateY(500, Easing.EaseInOutQuad)
            }
          },
          update = { chart ->
            if (hourlyData.isEmpty()) return@AndroidView
            val entries = hourlyData.map { usage ->
              BarEntry(usage.hour.toFloat(), (usage.totalSeconds / 60f), usage.dominantApp)
            }
            
            val barColors = hourlyData.map { usage ->
              when (usage.dominantApp.lowercase()) {
                "youtube", "instagram", "tiktok" -> 0xFFE1306C.toInt() // Pink/Red for Media/Social
                "chrome", "browser" -> 0xFF0EA5E9.toInt() // Light blue for Web
                "whatsapp", "messages", "phone" -> 0xFF22C55E.toInt() // Green for Comm
                "settings", "system launcher" -> 0xFF64748B.toInt() // Slate for System
                else -> 0xFF8B5CF6.toInt() // Purple for Others
              }
            }

            val labelColor = if (isDark) 0xFFE1E2E8.toInt() else 0xFF4B5563.toInt()
            val gridColor = if (isDark) 0x1AFFFFFF else 0x0D000000

            chart.xAxis.textColor = labelColor
            chart.xAxis.gridColor = gridColor
            chart.axisLeft.textColor = labelColor
            chart.axisLeft.gridColor = gridColor

            val dataSet = BarDataSet(entries, "Screen Time (minutes)").apply {
              colors = barColors
              valueTextColor = labelColor
              setDrawValues(false)
            }
            chart.data = BarData(dataSet).apply {
              barWidth = 0.8f
            }
            if (chart.data != null && chart.data.entryCount > 0 && chart.highestVisibleX == 0f) {
                chart.animateY(500, Easing.EaseInOutQuad)
            }
            chart.notifyDataSetChanged()
            chart.invalidate()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
        )
      }
    }

  // Hour by hour log below chart
    items(hourlyData.filter { it.totalSeconds > 0 }) { usage ->
      HourlyUsageRow(usage = usage)
    }
  }
}

@Composable
fun HourlyUsageRow(usage: HourlyUsage) {
    val hourText = if (usage.hour == 0) "12 AM" else if (usage.hour < 12) "${usage.hour} AM" else if (usage.hour == 12) "12 PM" else "${usage.hour - 12} PM"
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(hourText, style = MaterialTheme.typography.bodyMedium)
        Text(FormatUtils.formatDuration(usage.totalSeconds), style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUsageTab(
    apps: List<UsageDaily>, 
    totalSeconds: Int, 
    rules: com.safenest.parent.data.models.ScreenTimeRules,
    onSetLimit: (String, Long) -> Unit,
    onUpdateRules: (com.safenest.parent.data.models.ScreenTimeRules) -> Unit
) {
  if (apps.isEmpty()) {
    EmptyState(
      icon = Icons.Default.Apps,
      title = "No app usage",
      subtitle = "No apps used on this day"
    )
    return
  }

  val isDark = androidx.compose.foundation.isSystemInDarkTheme()
  var selectedApp by remember { mutableStateOf<UsageDaily?>(null) }
  var showScheduleSheet by remember { mutableStateOf(false) }
  val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      contentPadding = PaddingValues(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 80.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
    // Pie-chart style usage breakdown using MPAndroidChart
    item {
      com.safenest.parent.ui.components.GlassCard(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        padding = 0.dp
      ) {
        AndroidView(
          factory = { context ->
            com.github.mikephil.charting.charts.PieChart(context).apply {
              description.isEnabled = false
              isDrawHoleEnabled = true
              holeRadius = 52f
              setHoleColor(android.graphics.Color.TRANSPARENT)
              setTransparentCircleColor(android.graphics.Color.TRANSPARENT)
              setUsePercentValues(true)
              legend.isEnabled = false
              animateY(800, Easing.EaseInOutQuad)
            }
          },
          update = { chart ->
            val top5 = apps.sortedByDescending { it.totalSeconds }.take(5)
            val colors = listOf(0xFF4F46E5, 0xFF06B6D4, 0xFF8B5CF6, 0xFF10B981, 0xFFF59E0B)
            val entries = top5.mapIndexed { i, app ->
              com.github.mikephil.charting.data.PieEntry(
                app.totalSeconds.toFloat(),
                app.appName.take(10).ifEmpty { app.packageName.substringAfterLast(".") }
              )
            }
            val labelColor = if (isDark) 0xFFE1E2E8.toInt() else 0xFF111827.toInt()
            chart.setEntryLabelColor(labelColor)
            chart.setEntryLabelTextSize(11f)

            val ds = com.github.mikephil.charting.data.PieDataSet(entries, "Apps").apply {
              this.colors = colors.map { it.toInt() }
              sliceSpace = 3f
              setDrawValues(true)
              valueTextColor = labelColor
              valueTextSize = 11f
              valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                override fun getFormattedValue(value: Float) = "${value.toInt()}%"
              }
            }
            chart.data = com.github.mikephil.charting.data.PieData(ds)
            if (chart.data != null && chart.data.entryCount > 0) {
                chart.animateY(800, Easing.EaseInOutQuad)
            }
            chart.notifyDataSetChanged()
            chart.invalidate()
          },
          modifier = androidx.compose.ui.Modifier.fillMaxWidth().height(220.dp).padding(16.dp)
        )
      }
    }

    items(apps.sortedByDescending { it.totalSeconds }, key = { it.packageName }) { app ->
      val limitSeconds = rules.appLimits[app.packageName]
      AppUsageRow(
        appName = app.appName,
        packageName = app.packageName,
        totalSeconds = app.totalSeconds,
        sessionsCount = app.sessionsCount,
        totalScreenSeconds = totalSeconds,
        iconUrl = null,
        limitSeconds = limitSeconds,
        onClick = { selectedApp = app }
      )
    }
  }
    
    // Floating action button for Schedules
    ExtendedFloatingActionButton(
        onClick = { showScheduleSheet = true },
        modifier = androidx.compose.ui.Modifier
            .align(Alignment.BottomEnd)
            .padding(24.dp),
        containerColor = BluePrimary,
        contentColor = Color.White
    ) {
        Icon(Icons.Default.Schedule, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Schedules", fontWeight = FontWeight.Bold)
    }
  }

  if (selectedApp != null) {
      ModalBottomSheet(
          onDismissRequest = { selectedApp = null },
          sheetState = bottomSheetState
      ) {
          AppLimitBottomSheet(
              app = selectedApp!!,
              currentLimit = rules.appLimits[selectedApp!!.packageName],
              onSave = { packageName, limit -> 
                  onSetLimit(packageName, limit)
                  selectedApp = null
              },
              onCancel = { selectedApp = null }
          )
      }
  }

  if (showScheduleSheet) {
      ModalBottomSheet(
          onDismissRequest = { showScheduleSheet = false },
          sheetState = bottomSheetState
      ) {
          SchedulesBottomSheet(
              rules = rules,
              onSave = { updatedRules ->
                  onUpdateRules(updatedRules)
                  showScheduleSheet = false
              }
          )
      }
  }
}

@Composable
fun AppUsageRow(
    appName: String,
    packageName: String,
    totalSeconds: Int,
    sessionsCount: Int,
    totalScreenSeconds: Int,
    iconUrl: String?,
    limitSeconds: Long?,
    onClick: () -> Unit
) {
    val percent = if (totalScreenSeconds > 0) (totalSeconds.toFloat() / totalScreenSeconds) else 0f

    com.safenest.parent.ui.components.GlassCard(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        onClick = onClick,
        padding = 14.dp
    ) {
        Column(modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            Row(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // App icon with Coil if available
                if (!iconUrl.isNullOrEmpty()) {
                    coil.compose.AsyncImage(
                        model = iconUrl,
                        contentDescription = appName,
                        modifier = androidx.compose.ui.Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier.size(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            .background(com.safenest.parent.ui.theme.BluePrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = null, tint = com.safenest.parent.ui.theme.BluePrimary, modifier = androidx.compose.ui.Modifier.size(22.dp))
                    }
                }
                Spacer(modifier = androidx.compose.ui.Modifier.width(12.dp))
                Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                    androidx.compose.material3.Text(
                        appName.ifEmpty { packageName.substringAfterLast(".") },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    androidx.compose.material3.Text(
                        "$sessionsCount sessions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    androidx.compose.material3.Text(
                        FormatUtils.formatDuration(totalSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = com.safenest.parent.ui.theme.BluePrimary
                    )
                    if (limitSeconds != null) {
                        val limitText = if (limitSeconds == 0L) "Blocked" else "Limit: ${FormatUtils.formatDuration(limitSeconds.toInt())}"
                        val limitColor = if (limitSeconds == 0L) com.safenest.parent.ui.theme.RedDanger else com.safenest.parent.ui.theme.TealInfo
                        androidx.compose.material3.Text(
                            limitText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = limitColor
                        )
                    }
                }
            }
            // Usage percentage bar
            if (totalScreenSeconds > 0) {
                Spacer(modifier = androidx.compose.ui.Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { percent.coerceIn(0f, 1f) },
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth().height(4.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp)),
                    color = com.safenest.parent.ui.theme.BluePrimary,
                    trackColor = com.safenest.parent.ui.theme.BluePrimary.copy(alpha = 0.12f)
                )
                Spacer(modifier = androidx.compose.ui.Modifier.height(2.dp))
                androidx.compose.material3.Text(
                    "${(percent * 100).toInt()}% of total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebHistoryTab(
    websites: List<com.safenest.parent.data.models.WebHistory>,
    rules: com.safenest.parent.data.models.WebFilterRules,
    onUpdateRules: (com.safenest.parent.data.models.WebFilterRules) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(modifier = Modifier.fillMaxSize()) {
        if (websites.isEmpty()) {
            EmptyState(
                icon = Icons.Default.Language,
                title = "No web history",
                subtitle = "No websites visited on this day"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(websites, key = { it.url }) { site ->
                    com.safenest.parent.ui.components.GlassCard(padding = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = com.safenest.parent.ui.theme.TealInfo)
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(site.domain, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                                Text(site.title.ifEmpty { site.url }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        
        // Floating action button for Filters
        ExtendedFloatingActionButton(
            onClick = { showFilterSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = com.safenest.parent.ui.theme.BluePrimary,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Web Filters", fontWeight = FontWeight.Bold)
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = bottomSheetState
        ) {
            WebFilterBottomSheet(
                rules = rules,
                onSave = { updatedRules ->
                    onUpdateRules(updatedRules)
                    showFilterSheet = false
                }
            )
        }
    }
}

@Composable
fun SearchesTab(searches: List<com.safenest.parent.data.models.SearchEntry>) {
    if (searches.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Search,
            title = "No searches",
            subtitle = "No searches performed on this day"
        )
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(searches) { search ->
            com.safenest.parent.ui.components.GlassCard(padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = com.safenest.parent.ui.theme.BluePrimary)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(search.query, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("${search.platform} • ${FormatUtils.formatTimeOnly(search.timestamp)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AppLimitBottomSheet(
    app: UsageDaily,
    currentLimit: Long?,
    onSave: (String, Long) -> Unit,
    onCancel: () -> Unit
) {
    var isBlocked by remember { mutableStateOf(currentLimit == 0L) }
    var limitMinutes by remember { mutableStateOf(if (currentLimit != null && currentLimit > 0) (currentLimit / 60).toFloat() else 60f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Apps, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = app.appName.ifEmpty { app.packageName.substringAfterLast(".") },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "App Usage Rules",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Block Completely Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Block App Completely", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Child will not be able to open this app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = isBlocked, onCheckedChange = { isBlocked = it })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Time Limit Slider
        if (!isBlocked) {
            com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Time Limit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            FormatUtils.formatDuration((limitMinutes * 60).toInt()),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = limitMinutes,
                        onValueChange = { limitMinutes = it },
                        valueRange = 5f..360f,
                        steps = 70, // 5 min increments
                        colors = SliderDefaults.colors(
                            thumbColor = BluePrimary,
                            activeTrackColor = BluePrimary
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = { onSave(app.packageName, -1L) }, // -1 means remove limit
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Remove Limit")
            }
            Button(
                onClick = { 
                    val finalLimit = if (isBlocked) 0L else (limitMinutes * 60).toLong()
                    onSave(app.packageName, finalLimit)
                },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Text("Save Rules")
            }
        }
    }
}

@Composable
fun WebFilterBottomSheet(
    rules: com.safenest.parent.data.models.WebFilterRules,
    onSave: (com.safenest.parent.data.models.WebFilterRules) -> Unit
) {
    var safesearchEnabled by remember { mutableStateOf(rules.safesearchEnabled) }
    var youtubeRestricted by remember { mutableStateOf(rules.youtubeRestricted) }
    var whitelistOnly by remember { mutableStateOf(rules.whitelistOnly) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(com.safenest.parent.ui.theme.BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Language, contentDescription = null, tint = com.safenest.parent.ui.theme.BluePrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Web Filtering",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Protect your child from harmful content",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // SafeSearch Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enforce SafeSearch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Filters explicit results on Google, Bing, and DuckDuckGo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = safesearchEnabled, onCheckedChange = { safesearchEnabled = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // YouTube Restricted Mode Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("YouTube Restricted Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Hides potentially mature videos on YouTube", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = youtubeRestricted, onCheckedChange = { youtubeRestricted = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Whitelist Only Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Strict Whitelist Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Blocks ALL websites except manually approved ones", style = MaterialTheme.typography.bodySmall, color = com.safenest.parent.ui.theme.RedDanger)
                }
                Switch(checked = whitelistOnly, onCheckedChange = { whitelistOnly = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onSave(
                    rules.copy(
                        safesearchEnabled = safesearchEnabled,
                        youtubeRestricted = youtubeRestricted,
                        whitelistOnly = whitelistOnly
                    )
                )
                .clip(RoundedCornerShape(16.dp))
                .background(BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Apps, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = app.appName.ifEmpty { app.packageName.substringAfterLast(".") },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "App Usage Rules",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Block Completely Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Block App Completely", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Child will not be able to open this app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = isBlocked, onCheckedChange = { isBlocked = it })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Time Limit Slider
        if (!isBlocked) {
            com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Time Limit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            FormatUtils.formatDuration((limitMinutes * 60).toInt()),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = limitMinutes,
                        onValueChange = { limitMinutes = it },
                        valueRange = 5f..360f,
                        steps = 70, // 5 min increments
                        colors = SliderDefaults.colors(
                            thumbColor = BluePrimary,
                            activeTrackColor = BluePrimary
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = { onSave(app.packageName, -1L) }, // -1 means remove limit
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Remove Limit")
            }
            Button(
                onClick = { 
                    val finalLimit = if (isBlocked) 0L else (limitMinutes * 60).toLong()
                    onSave(app.packageName, finalLimit)
                },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Text("Save Rules")
            }
        }
    }
}

@Composable
fun WebFilterBottomSheet(
    rules: com.safenest.parent.data.models.WebFilterRules,
    onSave: (com.safenest.parent.data.models.WebFilterRules) -> Unit
) {
    var safesearchEnabled by remember { mutableStateOf(rules.safesearchEnabled) }
    var youtubeRestricted by remember { mutableStateOf(rules.youtubeRestricted) }
    var whitelistOnly by remember { mutableStateOf(rules.whitelistOnly) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(com.safenest.parent.ui.theme.BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Language, contentDescription = null, tint = com.safenest.parent.ui.theme.BluePrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Web Filtering",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Protect your child from harmful content",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // SafeSearch Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enforce SafeSearch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Filters explicit results on Google, Bing, and DuckDuckGo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = safesearchEnabled, onCheckedChange = { safesearchEnabled = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // YouTube Restricted Mode Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("YouTube Restricted Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Hides potentially mature videos on YouTube", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = youtubeRestricted, onCheckedChange = { youtubeRestricted = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Whitelist Only Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Strict Whitelist Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Blocks ALL websites except manually approved ones", style = MaterialTheme.typography.bodySmall, color = com.safenest.parent.ui.theme.RedDanger)
                }
                Switch(checked = whitelistOnly, onCheckedChange = { whitelistOnly = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onSave(
                    rules.copy(
                        safesearchEnabled = safesearchEnabled,
                        youtubeRestricted = youtubeRestricted,
                        whitelistOnly = whitelistOnly
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = com.safenest.parent.ui.theme.BluePrimary)
        ) {
            Text("Save Filters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SchedulesBottomSheet(
    rules: com.safenest.parent.data.models.ScreenTimeRules,
    onSave: (com.safenest.parent.data.models.ScreenTimeRules) -> Unit
) {
    var bedtimeEnabled by remember { mutableStateOf(rules.bedtimeEnabled) }
    var schoolModeEnabled by remember { mutableStateOf(rules.schoolModeEnabled) }
    var homeworkModeEnabled by remember { mutableStateOf(rules.homeworkModeEnabled) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(com.safenest.parent.ui.theme.BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Schedule, contentDescription = null, tint = com.safenest.parent.ui.theme.BluePrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Automated Schedules",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Automatically manage device access",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Bedtime Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bedtime Routine", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Locks device from 9:00 PM to 7:00 AM", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = bedtimeEnabled, onCheckedChange = { bedtimeEnabled = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // School Mode Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("School Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Only educational apps allowed during school", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = schoolModeEnabled, onCheckedChange = { schoolModeEnabled = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Homework Mode Toggle
        com.safenest.parent.ui.components.GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Homework Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Blocks games and social media for 2 hours", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = homeworkModeEnabled, onCheckedChange = { homeworkModeEnabled = it }, modifier = Modifier.padding(start = 16.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onSave(
                    rules.copy(
                        bedtimeEnabled = bedtimeEnabled,
                        schoolModeEnabled = schoolModeEnabled,
                        homeworkModeEnabled = homeworkModeEnabled
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = com.safenest.parent.ui.theme.BluePrimary)
        ) {
            Text("Save Schedules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
