package com.safenest.parent.presentation.contacts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.Contact
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
  viewModel: ContactsViewModel = hiltViewModel()
) {
  val contacts by viewModel.contacts.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  var searchQuery by remember { mutableStateOf("") }
  var selectedContact by remember { mutableStateOf<Contact?>(null) }

  val filteredContacts = contacts.filter { contact ->
    searchQuery.isEmpty() ||
      contact.name.contains(searchQuery, true) ||
      contact.phoneNumber.contains(searchQuery)
  }.sortedWith(compareByDescending<Contact> { it.isFlagged }.thenBy { it.name })

  Column(modifier = Modifier.fillMaxSize()) {
    // Custom transparent header (no solid LargeTopAppBar layer)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          "Contacts",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          "${filteredContacts.size} contacts",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search contacts...") },
      leadingIcon = { Icon(Icons.Default.Search, "Search") },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Default.Clear, "Clear")
          }
        }
      },
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
      singleLine = true,
      shape = RoundedCornerShape(16.dp)
    )

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when {
        isLoading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BluePrimary)
          }
        }
        filteredContacts.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState(
              icon = Icons.Default.Person,
              title = "No contacts",
              subtitle = "Phone contacts from child's device will appear here"
            )
          }
        }
        else -> {
          LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(filteredContacts, key = { it.id }) { contact ->
              ContactCard(
                contact = contact,
                isExpanded = selectedContact?.id == contact.id,
                onTap = {
                  selectedContact = if (selectedContact?.id == contact.id) null else contact
                },
                onBlock = { viewModel.blockContact(contact.id) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ContactCard(
  contact: Contact,
  isExpanded: Boolean,
  onTap: () -> Unit,
  onBlock: () -> Unit
) {

  GlassCard(padding = 0.dp, onClick = onTap) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .animateContentSize(animationSpec = spring())
    ) {      // Contact header row
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Avatar with initial
        Box(
          modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(
              if (contact.isFlagged) OrangeWarning.copy(alpha = 0.2f)
              else BluePrimary.copy(alpha = 0.15f)
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(
            contact.name.take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (contact.isFlagged) OrangeWarning else BluePrimary
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              contact.name.ifEmpty { "Unknown" },
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onBackground
            )
            if (contact.isFlagged) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.Default.Warning, "Flagged", tint = OrangeWarning, modifier = Modifier.size(16.dp))
            }
            if (contact.isBlocked) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(shape = RoundedCornerShape(6.dp), color = RedDanger.copy(alpha = 0.1f)) {
                Text("BLOCKED", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = RedDanger, fontWeight = FontWeight.Bold)
              }
            }
          }
          Text(
            contact.phoneNumber,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          // Stats row
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(top = 4.dp)
          ) {
            if (contact.totalMessagesSent + contact.totalMessagesReceived > 0) {
              Text(
                "💬 ${contact.totalMessagesSent + contact.totalMessagesReceived}",
                style = MaterialTheme.typography.labelSmall,
                color = TealInfo
              )
            }
            if (contact.totalCalls > 0) {
              Text(
                "📞 ${contact.totalCalls}",
                style = MaterialTheme.typography.labelSmall,
                color = IndigoAnalytics
              )
            }
            contact.platforms.take(2).forEach { platform ->
              Surface(shape = RoundedCornerShape(6.dp), color = PurpleAI.copy(alpha = 0.1f)) {
                Text(
                  platform,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                  style = MaterialTheme.typography.labelSmall,
                  color = PurpleAI
                )
              }
            }
          }
          if (contact.riskLevel.isNotEmpty() && contact.riskLevel != "low") {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = (if (contact.riskLevel == "high") RedDanger else OrangeWarning).copy(alpha = 0.1f),
              modifier = Modifier.padding(top = 4.dp)
            ) {
              Text(
                "Risk: ${contact.riskLevel.uppercase()}",
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (contact.riskLevel == "high") RedDanger else OrangeWarning,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
        Column(horizontalAlignment = Alignment.End) {
          Icon(
            if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = SecondaryText
          )
        }
      }

      // Expanded: call history + actions
      AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically(),
        exit = shrinkVertically()
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = GlassBorder, thickness = 1.dp)
          // Action buttons
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (!contact.isBlocked) {
              OutlinedButton(
                onClick = onBlock,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RedDanger),
                border = androidx.compose.foundation.BorderStroke(1.dp, RedDanger.copy(alpha = 0.5f))
              ) {
                Icon(Icons.Default.Block, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Block")
              }
            } else {
              OutlinedButton(
                onClick = { /* unblock */ },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenSuccess)
              ) {
                Text("Unblock")
              }
            }
          }

          // Call history section - show if totalCalls > 0
          if (contact.totalCalls > 0) {
            HorizontalDivider(color = GlassBorder, thickness = 1.dp)
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                "Communication Summary",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
              )
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("📞", fontSize = 20.sp)
                    Text("${contact.totalCalls}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IndigoAnalytics)
                    Text("Calls", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
                GlassCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("💬", fontSize = 20.sp)
                    Text("${contact.totalMessagesSent + contact.totalMessagesReceived}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TealInfo)
                    Text("Messages", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

