package com.safenest.child.vault.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.child.vault.VaultViewModel

val SuccessGreen = Color(0xFF00E676)
val AlertAmber = Color(0xFFFFAB40)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultDashboardScreen(
    viewModel: VaultViewModel,
    onNavigateToMessages: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToLocation: () -> Unit,
    onNavigateToCalls: () -> Unit,
    onNavigateToWeb: () -> Unit,
    onNavigateToSearches: () -> Unit,
    onNavigateToMedia: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vault Dashboard", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy),
                actions = {
                    IconButton(onClick = { viewModel.lockVault() }) {
                        Icon(Icons.Default.Lock, "Lock", tint = Color.White)
                    }
                }
            )
        },
        containerColor = DeepNavy
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item { DashboardCard("Messages", Icons.Default.Message, BluePrimary, onNavigateToMessages) }
            item { DashboardCard("App Sessions", Icons.Default.Apps, SuccessGreen, onNavigateToApps) }
            item { DashboardCard("Location", Icons.Default.LocationOn, AlertAmber, onNavigateToLocation) }
            item { DashboardCard("Call Log", Icons.Default.Call, DangerRed, onNavigateToCalls) }
            item { DashboardCard("Web History", Icons.Default.Language, BluePrimary, onNavigateToWeb) }
            item { DashboardCard("Searches", Icons.Default.Search, SuccessGreen, onNavigateToSearches) }
            item { DashboardCard("Media Vault", Icons.Default.PhotoCamera, Color(0xFFAA00FF), onNavigateToMedia) }
        }
    }
}

@Composable
fun DashboardCard(title: String, icon: ImageVector, accentColor: Color, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassWhite),
        border = BorderStroke(1.dp, GlassBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

