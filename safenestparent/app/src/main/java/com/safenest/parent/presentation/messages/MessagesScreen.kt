package com.safenest.parent.presentation.messages

import androidx.compose.animation.*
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
import com.safenest.parent.ui.components.scalePressEffect
import com.safenest.parent.ui.components.minimumTouchTarget
import com.safenest.parent.ui.components.automatedSemantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.data.models.Call
import com.safenest.parent.data.models.Message
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Platform icon emojis & colors
private fun platformEmoji(platform: String) = when (platform.lowercase()) {
    "whatsapp" -> "💬"
    "instagram" -> "📸"
    "telegram" -> "✈️"
    "snapchat" -> "👻"
    "tiktok" -> "🎵"
    "discord" -> "🎮"
    "facebook" -> "📘"
    "sms" -> "📱"
    else -> "💬"
}

private fun platformColor(platform: String) = when (platform.lowercase()) {
    "whatsapp" -> Color(0xFF25D366)
    "instagram" -> Color(0xFFE1306C)
    "telegram" -> Color(0xFF0088CC)
    "snapchat" -> Color(0xFFFFFC00)
    "tiktok" -> Color(0xFF010101)
    "discord" -> Color(0xFF5865F2)
    "facebook" -> Color(0xFF1877F2)
    else -> BluePrimary
}

@Composable
fun MessagesScreen(
    platform: String? = null,
    contactId: String? = null,
    viewModel: MessagesViewModel = hiltViewModel()
) {
    val recentMessages by viewModel.recentMessages.collectAsState()
    val calls by viewModel.calls.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Texts", "Calls")
    var selectedConvoContact by remember { mutableStateOf<String?>(null) }

    // Group messages by platform or show specific platform
    val filteredMessages = remember(recentMessages, platform, contactId) {
        recentMessages.filter { msg ->
            val msgPlatform = if (msg.platform.isEmpty()) "sms" else msg.platform
            val matchPlatform = platform == null || msgPlatform.equals(platform, ignoreCase = true)
            val matchContact = contactId == null || msg.contactId.equals(contactId, ignoreCase = true) || msg.contactName.equals(contactId, ignoreCase = true)
            matchPlatform && matchContact
        }
    }

    val filteredCalls = remember(calls, platform, contactId) {
        calls.filter { call ->
            val callPlatform = if (call.platform.isEmpty()) "phone" else call.platform
            val targetPlatform = if (platform?.lowercase() == "sms") "phone" else platform
            val matchPlatform = targetPlatform == null || callPlatform.equals(targetPlatform, ignoreCase = true)
            val matchContact = contactId == null || call.contactName.equals(contactId, ignoreCase = true) || call.contactNumber.equals(contactId, ignoreCase = true)
            matchPlatform && matchContact
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (platform != null) platform.replaceFirstChar { it.uppercase() } else "Messages & Calls",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "${filteredMessages.size} messages",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = BluePrimary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index; selectedConvoContact = null },
                    text = {
                        Text(
                            title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        AnimatedContent(
            targetState = selectedTab to selectedConvoContact,
            transitionSpec = {
                if (targetState.first != initialState.first) {
                    // Tab switch animation
                    if (targetState.first > initialState.first) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
                    }
                } else {
                    // Conversation enter/exit animation
                    if (targetState.second != null) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
                    }
                }
            },
            label = "tab_content_animation"
        ) { (tab, convo) ->
            when (tab) {
                0 -> {
                    if (convo != null) {
                        // Conversation view for selected contact
                        ConversationView(
                            messages = filteredMessages.filter {
                                it.contactName.equals(convo, ignoreCase = true) ||
                                it.contactId.equals(convo, ignoreCase = true)
                            },
                            contactName = convo,
                            onBack = { selectedConvoContact = null }
                        )
                    } else {
                        // Show grouped conversations
                        if (platform != null) {
                            // Single platform: show conversation list
                            ConversationList(
                                messages = filteredMessages,
                                platform = platform,
                                onContactTap = { selectedConvoContact = it }
                            )
                        } else {
                            // All platforms: show platform tiles
                            AllPlatformView(
                                messages = filteredMessages,
                                onContactTap = { selectedConvoContact = it }
                            )
                        }
                    }
                }
                1 -> CallsList(calls = filteredCalls)
            }
        }
    }
}

@Composable
fun AllPlatformView(
    messages: List<Message>,
    onContactTap: (String) -> Unit
) {
    if (messages.isEmpty()) {
        com.safenest.parent.ui.components.EmptyMessagesState()
        return
    }

    // Group by platform, then by contact within platform
    val byPlatform = messages.groupBy { it.platform.ifEmpty { "sms" } }
    val contactsByPlatform = byPlatform.mapValues { (_, msgs) ->
        msgs.groupBy { it.contactName.ifEmpty { it.contactId } }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        contactsByPlatform.entries.sortedByDescending { it.value.values.flatten().maxOfOrNull { m -> m.timestamp } ?: 0L }.forEach { (plat, contacts) ->
            item {
                val platColor = platformColor(plat)
                val platEmoji = platformEmoji(plat)
                // Platform header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(platColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) { Text(platEmoji, fontSize = 16.sp) }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        plat.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = platColor.copy(alpha = 0.1f)) {
                        Text(
                            "${contacts.size} contacts",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = platColor
                        )
                    }
                }
            }
            // Contacts within this platform
            contacts.entries.sortedByDescending { it.value.maxOfOrNull { m -> m.timestamp } ?: 0L }.forEach { (contact, msgs) ->
                item {
                    ConversationTile(
                        contactName = contact,
                        messages = msgs,
                        platform = plat,
                        onTap = { onContactTap(contact) }
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationList(
    messages: List<Message>,
    platform: String,
    onContactTap: (String) -> Unit
) {
    if (messages.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Message,
            title = "No messages",
            subtitle = "No messages found for ${platform.replaceFirstChar { it.uppercase() }}"
        )
        return
    }

    val byContact = messages.groupBy { it.contactName.ifEmpty { it.contactId } }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        byContact.entries.sortedByDescending { it.value.maxOfOrNull { m -> m.timestamp } ?: 0L }.forEach { (contact, msgs) ->
            item {
                ConversationTile(
                    contactName = contact,
                    messages = msgs,
                    platform = platform,
                    onTap = { onContactTap(contact) }
                )
            }
        }
    }
}

@Composable
fun ConversationTile(
    contactName: String,
    messages: List<Message>,
    platform: String,
    onTap: () -> Unit
) {
    val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
    val lastMsg = messages.maxByOrNull { it.timestamp }
    val hasFlags = messages.any { it.aiFlags.isNotEmpty() }
    val platColor = platformColor(platform)

    GlassCard(
        padding = 0.dp,
        onClick = onTap,
        modifier = Modifier
            .minimumTouchTarget()
            .scalePressEffect(onClick = onTap)
            .automatedSemantics(
                label = "Conversation with $contactName, ${messages.size} messages",
                role = androidx.compose.ui.semantics.Role.Button,
                onClick = onTap
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier.size(50.dp).clip(CircleShape).background(platColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contactName.take(1).uppercase().ifEmpty { "?" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = platColor
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        contactName.ifEmpty { "Unknown" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (hasFlags) {
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = RedDanger.copy(alpha = 0.1f)) {
                            Text(
                                "⚠ Flagged",
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = RedDanger,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    lastMsg?.messageText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (lastMsg != null) fmt.format(Date(lastMsg.timestamp)) else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = platColor.copy(alpha = 0.1f)) {
                    Text(
                        "${messages.size}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = platColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationView(
    messages: List<Message>,
    contactName: String,
    onBack: () -> Unit
) {
    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    val sorted = messages.sortedBy { it.timestamp }

    Column(modifier = Modifier.fillMaxSize()) {
        // Conversation header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back", tint = PrimaryText)
            }
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(BluePrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(contactName.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BluePrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contactName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("${sorted.size} messages", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            reverseLayout = false
        ) {
            items(sorted, key = { it.id }) { msg ->
                val isOutgoing = msg.direction == "outgoing"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.8f),
                        horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isOutgoing) 16.dp else 4.dp,
                                bottomEnd = if (isOutgoing) 4.dp else 16.dp
                            ),
                            color = if (isOutgoing) BluePrimary.copy(alpha = 0.15f)
                                   else Color.White.copy(alpha = 0.6f),
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    msg.messageText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (msg.aiFlags.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Warning, null, tint = RedDanger, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(msg.aiFlags.joinToString(", "), style = MaterialTheme.typography.labelSmall, color = RedDanger)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            fmt.format(Date(msg.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CallsList(calls: List<Call>) {
    if (calls.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Call,
            title = "No calls",
            subtitle = "No recent calls found."
        )
        return
    }

    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(calls, key = { it.id }) { call ->
            val dirIcon = when (call.direction) {
                "incoming" -> Icons.Default.CallReceived
                "outgoing" -> Icons.Default.CallMade
                else -> Icons.Default.CallMissed
            }
            val dirColor = when (call.direction) {
                "incoming" -> GreenSuccess
                "outgoing" -> BluePrimary
                else -> RedDanger
            }
            GlassCard(padding = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(dirColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(dirIcon, contentDescription = call.direction, tint = dirColor, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            call.contactName.ifEmpty { call.contactNumber },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "${call.direction.replaceFirstChar { it.uppercase() }} • ${fmt.format(Date(call.startTime))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (call.platform.isNotEmpty() && call.platform != "phone") {
                            Text(call.platform.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = TealInfo)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (call.durationSeconds > 0) {
                            val m = call.durationSeconds / 60; val s = call.durationSeconds % 60
                            Text("${m}m ${s}s", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = dirColor)
                        } else {
                            Text("Missed", style = MaterialTheme.typography.labelMedium, color = RedDanger)
                        }
                    }
                }
            }
        }
    }
}