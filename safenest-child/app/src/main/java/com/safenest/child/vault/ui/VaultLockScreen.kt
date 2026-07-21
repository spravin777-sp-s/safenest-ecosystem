package com.safenest.child.vault.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.child.vault.VaultState
import com.safenest.child.vault.VaultViewModel
import kotlinx.coroutines.launch

val DeepNavy = Color(0xFF0A0E1A)
val GlassWhite = Color.White.copy(alpha = 0.12f)
val GlassBorder = Color.White.copy(alpha = 0.08f)
val BluePrimary = Color(0xFF2979FF)
val DangerRed = Color(0xFFFF1744)

@Composable
fun VaultLockScreen(
    viewModel: VaultViewModel,
    onUnlockSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var pin by remember { mutableStateOf("") }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState) {
        when (uiState) {
            is VaultState.Unlocked -> onUnlockSuccess()
            is VaultState.WrongPin -> {
                pin = ""
                // Shake animation
                scope.launch {
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(15f, tween(50))
                    shakeOffset.animateTo(-15f, tween(50))
                    shakeOffset.animateTo(0f, tween(50))
                }
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Security,
            contentDescription = "Shield",
            tint = BluePrimary,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Enter Vault PIN",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        
        if (uiState is VaultState.WrongPin) {
            Text(
                text = "Wrong PIN. ${(uiState as VaultState.WrongPin).attemptsLeft} attempts left.",
                color = DangerRed,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else if (uiState is VaultState.Lockout) {
            Text(
                text = "Vault Locked. Try again later.",
                color = DangerRed,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(48.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.offset(x = shakeOffset.value.dp)
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .border(1.dp, BluePrimary, CircleShape)
                        .background(if (index < pin.length) BluePrimary else Color.Transparent)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(64.dp))
        
        NumberPad(
            onNumberClick = { 
                if (pin.length < 4 && uiState !is VaultState.Lockout) {
                    pin += it
                    if (pin.length == 4) {
                        viewModel.unlockAttempt(pin)
                    }
                }
            },
            onBackspaceClick = {
                if (pin.isNotEmpty()) {
                    pin = pin.dropLast(1)
                }
            }
        )
    }
}

@Composable
fun NumberPad(onNumberClick: (String) -> Unit, onBackspaceClick: () -> Unit) {
    val buttons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "back")
    )
    
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for (row in buttons) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (btn in row) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(if (btn.isNotEmpty() && btn != "back") GlassWhite else Color.Transparent)
                            .clickable(enabled = btn.isNotEmpty()) {
                                if (btn == "back") onBackspaceClick() else onNumberClick(btn)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (btn == "back") {
                            Icon(Icons.Default.Backspace, "Backspace", tint = Color.White)
                        } else if (btn.isNotEmpty()) {
                            Text(btn, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
