package com.safenest.parent.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.parent.data.network.ConnectivityObserver
import com.safenest.parent.ui.theme.OnlineGreen
import com.safenest.parent.ui.theme.WarningAmber

sealed class SyncBannerState {
    object Hidden : SyncBannerState()
    object Offline : SyncBannerState()
    data class Replaying(val count: Int) : SyncBannerState()
    object Synced : SyncBannerState()
}

@Composable
fun ConnectivityBanner(
    networkStatus: ConnectivityObserver.Status,
    isReplaying: Boolean,
    pendingMutationsCount: Int,
    onForceSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerState by remember(networkStatus, isReplaying, pendingMutationsCount) {
        derivedStateOf {
            when {
                networkStatus == ConnectivityObserver.Status.Lost || networkStatus == ConnectivityObserver.Status.Unavailable -> {
                    SyncBannerState.Offline
                }
                isReplaying -> {
                    SyncBannerState.Replaying(pendingMutationsCount)
                }
                else -> SyncBannerState.Hidden
            }
        }
    }

    AnimatedVisibility(
        visible = bannerState !is SyncBannerState.Hidden,
        enter = expandVertically(animationSpec = tween(300)) + fadeIn(),
        exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(),
        modifier = modifier
    ) {
        val (bgColor, icon, text) = when (bannerState) {
            is SyncBannerState.Offline -> Triple(
                WarningAmber.copy(alpha = 0.9f),
                Icons.Default.CloudOff,
                if (pendingMutationsCount > 0) "Offline — $pendingMutationsCount action(s) queued" else "Offline — Using Cached Data"
            )
            is SyncBannerState.Replaying -> Triple(
                Color(0xFF1F6FEB).copy(alpha = 0.9f),
                Icons.Default.Sync,
                "Syncing $pendingMutationsCount queued change(s)..."
            )
            is SyncBannerState.Synced -> Triple(
                OnlineGreen.copy(alpha = 0.9f),
                Icons.Default.Refresh,
                "All changes synced to cloud"
            )
            else -> Triple(Color.Transparent, Icons.Default.Sync, "")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgColor)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (bannerState is SyncBannerState.Offline && pendingMutationsCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { onForceSyncClick() }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Retry",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
