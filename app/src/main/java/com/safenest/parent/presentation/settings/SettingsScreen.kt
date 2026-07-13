package com.safenest.parent.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel = hiltViewModel(),
  onLogout: () -> Unit = {}
) {
  val childProfile by viewModel.childProfile.collectAsState()
  var showPinDialog by remember { mutableStateOf(false) }
  var pinInput by remember { mutableStateOf("") }
  var pinSaved by remember { mutableStateOf(false) }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Text("Settings", style = MaterialTheme.typography.headlineMedium)
    }

    item {
      Text("Child Profile", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
    }

    item {
      SettingsCard(
        title = childProfile.name.ifEmpty { "Child Name" },
        subtitle = "Age: ${childProfile.age}",
        icon = Icons.Default.Person,
        onClick = { /* Navigate to profile edit */ }
      )
    }

    item {
      Text("Security", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
    }

    item {
      SettingsCard(
        title = "Child Data PIN",
        subtitle = if (pinSaved) "PIN saved" else "Set PIN for child's data viewer",
        icon = Icons.Default.Lock,
        onClick = { showPinDialog = true }
      )
    }

    item {
      Text("Account", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
    }

    item {
      SettingsCard(
        title = "Logout",
        subtitle = "Sign out of SafeNest",
        icon = Icons.Default.Logout,
        onClick = { viewModel.logout(onLogout) },
        isDestructive = true
      )
    }
  }

  if (showPinDialog) {
    AlertDialog(
      onDismissRequest = { showPinDialog = false },
      title = { Text("Set Child Data PIN") },
      text = {
        Column {
          Text("This PIN protects the child's data viewer on their device.")
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = pinInput,
            onValueChange = { if (it.length <= 6) pinInput = it },
            label = { Text("4-6 digit PIN") },
            singleLine = true
          )
        }
      },
      confirmButton = {
        TextButton(onClick = {
          viewModel.setChildPin(pinInput)
          pinSaved = true
          showPinDialog = false
          pinInput = ""
        }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showPinDialog = false; pinInput = "" }) { Text("Cancel") }
      }
    )
  }
}

@Composable
fun SettingsCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit, isDestructive: Boolean = false) {
    com.safenest.parent.ui.components.GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        padding = 16.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = if (isDestructive) com.safenest.parent.ui.theme.RedDanger else com.safenest.parent.ui.theme.BluePrimary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (isDestructive) com.safenest.parent.ui.theme.RedDanger else MaterialTheme.colorScheme.onBackground)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}