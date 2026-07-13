package com.safenest.parent.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.ChatMessage
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyChatScreen(
  viewModel: ChatViewModel = hiltViewModel()
) {
  val messages by viewModel.chatMessages.collectAsState()
  var textState by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Column(modifier = Modifier.fillMaxSize().imePadding()) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier.size(46.dp).clip(CircleShape).background(BluePrimary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) { Text("👨‍👩‍👧", fontSize = 22.sp) }
      Spacer(Modifier.width(12.dp))
      Column {
        Text("Family Chat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Private family messages", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    HorizontalDivider(color = Color.Black.copy(alpha = 0.06f))

    // Messages
    if (messages.isEmpty()) {
      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        EmptyState(
          icon = Icons.Default.Send,
          title = "No messages yet",
          subtitle = "Send your first message to your child!"
        )
      }
    } else {
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(messages, key = { it.id }) { msg ->
          ChatBubble(message = msg)
        }
      }
    }

    // Compose bar
    GlassCard(padding = 0.dp, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = textState,
          onValueChange = { textState = it },
          modifier = Modifier.weight(1f),
          placeholder = { Text("Message your child...") },
          maxLines = 4,
          shape = RoundedCornerShape(20.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BluePrimary,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color.White.copy(alpha = 0.5f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.3f)
          )
        )
        Spacer(Modifier.width(8.dp))
        FilledIconButton(
          onClick = {
            if (textState.isNotBlank()) {
              viewModel.sendMessage(textState)
              textState = ""
            }
          },
          enabled = textState.isNotBlank(),
          modifier = Modifier.size(48.dp),
          shape = CircleShape,
          colors = IconButtonDefaults.filledIconButtonColors(containerColor = BluePrimary)
        ) {
          Icon(Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(22.dp))
        }
      }
    }
  }
}

@Composable
fun ChatBubble(message: ChatMessage) {
  val isParent = message.senderRole == "parent"
  val format = SimpleDateFormat("h:mm a", Locale.getDefault())

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isParent) Arrangement.End else Arrangement.Start
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(0.78f),
      horizontalAlignment = if (isParent) Alignment.End else Alignment.Start
    ) {
      // Role label
      Text(
        if (isParent) "You" else "Child",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
      )
      // Bubble
      Surface(
        shape = RoundedCornerShape(
          topStart = 20.dp,
          topEnd = 20.dp,
          bottomStart = if (isParent) 20.dp else 6.dp,
          bottomEnd = if (isParent) 6.dp else 20.dp
        ),
        color = if (isParent) BluePrimary else Color.White.copy(alpha = 0.7f),
        shadowElevation = 1.dp
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
          Text(
            message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isParent) Color.White else PrimaryText
          )
        }
      }
      // Timestamp
      Text(
        format.format(Date(message.timestamp)),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
      )
      // Read receipt
      if (isParent && message.readAt != null) {
        Text(
          "✓✓ Seen",
          style = MaterialTheme.typography.labelSmall,
          color = BluePrimary,
          modifier = Modifier.padding(horizontal = 6.dp)
        )
      }
    }
  }
}