package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CapturedNotification
import com.example.data.model.NotificationChannelApp
import com.example.data.model.ReplyDispatchResult
import com.example.data.model.SmartMessageFilter
import com.example.ui.components.NotificationChannelBadge
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TelegramSky
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<CapturedNotification>,
    pinnedSenders: Set<String> = emptySet(),
    listenerGranted: Boolean,
    onOpenListenerSettings: () -> Unit,
    onOpenNotification: (CapturedNotification) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onTogglePinSender: (String) -> Unit = {},
    onSendReply: (CapturedNotification, String) -> ReplyDispatchResult = { _, _ -> ReplyDispatchResult.Unsupported },
    onMarkRead: (CapturedNotification) -> Boolean = { false },
) {
    var selectedFilter by rememberSaveable { mutableStateOf(SmartMessageFilter.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val unreadTotal = remember(notifications) {
        notifications.filter { !it.isRead }.sumOf { it.unreadCount.coerceAtLeast(1) }
    }

    val filtered = remember(notifications, pinnedSenders, selectedFilter, searchQuery) {
        val query = searchQuery.trim()
        notifications
            .filter { item ->
                val matchesFilter = when (selectedFilter) {
                    SmartMessageFilter.ALL -> true
                    SmartMessageFilter.UNREAD -> !item.isRead
                    SmartMessageFilter.REPLIABLE -> item.canReply
                    SmartMessageFilter.PINNED -> item.senderPinKey in pinnedSenders
                    SmartMessageFilter.WHATSAPP -> item.channel == NotificationChannelApp.WHATSAPP
                    SmartMessageFilter.TELEGRAM -> item.channel == NotificationChannelApp.TELEGRAM
                    SmartMessageFilter.MESSAGING -> item.channel == NotificationChannelApp.MESSAGING
                    SmartMessageFilter.X -> item.channel == NotificationChannelApp.X
                    SmartMessageFilter.OTHER -> item.channel == NotificationChannelApp.OTHER
                }
                val matchesSearch = query.isBlank() ||
                    item.sender.contains(query, ignoreCase = true) ||
                    item.message.contains(query, ignoreCase = true) ||
                    item.appName.contains(query, ignoreCase = true) ||
                    (item.conversationTitle?.contains(query, ignoreCase = true) == true) ||
                    item.recentMessages.any { it.text.contains(query, ignoreCase = true) }
                matchesFilter && matchesSearch
            }
            .sortedWith(
                compareByDescending<CapturedNotification> { it.senderPinKey in pinnedSenders }
                    .thenByDescending { !it.isRead }
                    .thenByDescending { it.timestampMillis }
            )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.notifications_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        if (unreadTotal > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldPulse.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("notif_unread_badge"),
                            ) {
                                Text(
                                    text = stringResource(R.string.msg_unread_count_badge, unreadTotal),
                                    color = EmeraldPulse,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.notifications_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
                if (notifications.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("notif_clear_all_btn"),
                    ) {
                        Text(stringResource(R.string.clear_all), color = LiveCoral)
                    }
                }
            }

            // Listener status banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                color = if (listenerGranted) EmeraldPulse.copy(alpha = 0.12f) else LiveCoral.copy(alpha = 0.12f),
                border = BorderStroke(
                    1.dp,
                    if (listenerGranted) EmeraldPulse.copy(alpha = 0.4f) else LiveCoral.copy(alpha = 0.4f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (listenerGranted) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = if (listenerGranted) EmeraldPulse else LiveCoral,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(
                                if (listenerGranted) R.string.notif_listener_active
                                else R.string.notif_listener_inactive
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                    }
                    if (!listenerGranted) {
                        Button(
                            onClick = onOpenListenerSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = IslandPureBlack),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.grant_now), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.msg_search_hint), color = TextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AuroraCyan) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("notif_search_input"),
            )

            Spacer(Modifier.height(10.dp))

            // Smart Filters Row
            val filters = listOf(
                SmartMessageFilter.ALL to R.string.msg_filter_all,
                SmartMessageFilter.UNREAD to R.string.msg_filter_unread,
                SmartMessageFilter.REPLIABLE to R.string.msg_filter_repliable,
                SmartMessageFilter.PINNED to R.string.msg_filter_pinned,
                SmartMessageFilter.WHATSAPP to R.string.notif_whatsapp,
                SmartMessageFilter.TELEGRAM to R.string.notif_telegram,
                SmartMessageFilter.MESSAGING to R.string.notif_messaging,
                SmartMessageFilter.X to R.string.notif_x,
                SmartMessageFilter.OTHER to R.string.notif_other,
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filters) { (filter, labelRes) ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(stringResource(labelRes)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraCyan.copy(alpha = 0.22f),
                            selectedLabelColor = AuroraCyan,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary,
                        ),
                        modifier = Modifier.testTag("notif_filter_${filter.name.lowercase()}"),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(44.dp))
                        Text(stringResource(R.string.notif_empty), color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("notif_list"),
                ) {
                    items(filtered, key = { it.key }) { notif ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { -it / 3 },
                        ) {
                            CapturedNotificationCard(
                                notif = notif,
                                isPinned = notif.senderPinKey in pinnedSenders,
                                onTogglePin = { onTogglePinSender(notif.senderPinKey) },
                                onSendReply = { text -> onSendReply(notif, text) },
                                onMarkRead = { onMarkRead(notif) },
                                onOpen = { onOpenNotification(notif) },
                                onDismiss = { onDismissNotification(notif.key) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CapturedNotificationCard(
    notif: CapturedNotification,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onSendReply: (String) -> ReplyDispatchResult,
    onMarkRead: () -> Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(notif.timestampMillis))
    var replyDraft by rememberSaveable(notif.key) { mutableStateOf("") }
    var replyStatusText by remember(notif.key) { mutableStateOf<String?>(null) }
    var replyStatusIsError by remember(notif.key) { mutableStateOf(false) }

    val sentSuccessLabel = stringResource(R.string.msg_reply_sent)
    val unsupportedLabel = stringResource(R.string.msg_reply_unsupported)
    val failedPattern = stringResource(R.string.msg_reply_failed)
    val readDoneLabel = stringResource(R.string.msg_mark_read_done)

    val dispatchReply: (String) -> Unit = { rawText ->
        when (val result = onSendReply(rawText)) {
            ReplyDispatchResult.Sent -> {
                replyDraft = ""
                replyStatusIsError = false
                replyStatusText = sentSuccessLabel
            }
            ReplyDispatchResult.Unsupported -> {
                replyStatusIsError = true
                replyStatusText = unsupportedLabel
            }
            is ReplyDispatchResult.Failed -> {
                replyStatusIsError = true
                replyStatusText = String.format(failedPattern, result.reason)
            }
            ReplyDispatchResult.EmptyText -> Unit
        }
    }

    val channelAccent = when (notif.channel) {
        NotificationChannelApp.WHATSAPP -> WhatsAppGreen
        NotificationChannelApp.TELEGRAM -> TelegramSky
        NotificationChannelApp.MESSAGING -> AuroraCyan
        NotificationChannelApp.X -> TextPrimary
        NotificationChannelApp.OTHER -> AuroraCyan
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = if (isPinned) 1.2.dp else 1.dp,
            color = when {
                isPinned -> SolarAmber.copy(alpha = 0.65f)
                !notif.isRead -> channelAccent.copy(alpha = 0.45f)
                else -> HairlineBorder
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notif_card_${notif.key}"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NotificationChannelBadge(channel = notif.channel, size = 38.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = notif.sender,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isPinned) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SolarAmber.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = stringResource(R.string.msg_pinned_badge),
                                    color = SolarAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (notif.isGroupConversation) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = stringResource(R.string.msg_group_badge),
                                tint = TextSecondary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        if (!notif.isRead && notif.unreadCount > 1) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EmeraldPulse.copy(alpha = 0.22f),
                            ) {
                                Text(
                                    text = "+${notif.unreadCount}",
                                    color = EmeraldPulse,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    val sourceLabel = notif.appName.ifBlank {
                        when (notif.channel) {
                            NotificationChannelApp.WHATSAPP -> stringResource(R.string.notif_whatsapp)
                            NotificationChannelApp.TELEGRAM -> stringResource(R.string.notif_telegram)
                            NotificationChannelApp.MESSAGING -> stringResource(R.string.notif_messaging)
                            NotificationChannelApp.X -> stringResource(R.string.notif_x)
                            NotificationChannelApp.OTHER -> notif.packageName
                        }
                    }
                    val subtitle = listOfNotNull(
                        sourceLabel,
                        notif.conversationTitle?.takeIf { it.isNotBlank() && it != notif.sender },
                    ).joinToString(" • ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = channelAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(timeText, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = TextSecondary)
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("notif_pin_btn_${notif.key}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = stringResource(
                            if (isPinned) R.string.msg_unpin_sender else R.string.msg_pin_sender
                        ),
                        tint = if (isPinned) SolarAmber else TextSecondary,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("notif_dismiss_btn_${notif.key}"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                }
            }

            // Thread history / message snippet
            val thread = notif.recentMessages
            if (thread.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    thread.takeLast(4).forEach { msg ->
                        val msgTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestampMillis))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (notif.isGroupConversation || msg.sender != notif.sender) {
                                    Text(
                                        text = msg.sender,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AuroraCyan,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (notif.isRead) TextSecondary else TextPrimary,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = msgTime,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            } else if (notif.message.isNotBlank()) {
                Text(
                    text = notif.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (notif.isRead) TextSecondary else TextPrimary,
                )
            }

            // Real RemoteInput Inline Quick Reply Composer (ONLY shown when notification supports RemoteInput)
            if (notif.canReply) {
                val quickPresets = listOf(
                    stringResource(R.string.msg_quick_reply_ok),
                    stringResource(R.string.msg_quick_reply_omw),
                    stringResource(R.string.msg_quick_reply_later),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notif_reply_section_${notif.key}"),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickPresets.forEachIndexed { idx, preset ->
                            OutlinedButton(
                                onClick = { dispatchReply(preset) },
                                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("notif_quick_chip_${idx}_${notif.key}"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                                    contentDescription = null,
                                    tint = EmeraldPulse,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(preset, color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = replyDraft,
                            onValueChange = { replyDraft = it },
                            placeholder = { Text(stringResource(R.string.msg_reply_hint), color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPulse,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_reply_input_${notif.key}"),
                        )
                        Button(
                            onClick = { dispatchReply(replyDraft) },
                            enabled = replyDraft.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPulse,
                                contentColor = IslandPureBlack,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("notif_reply_send_btn_${notif.key}"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.msg_send_reply),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.msg_send_reply), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (replyStatusText != null) {
                Text(
                    text = replyStatusText.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (replyStatusIsError) LiveCoral else EmeraldPulse,
                    modifier = Modifier.testTag("notif_reply_status_${notif.key}"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (notif.canMarkAsReadExternally && !notif.isRead) {
                    TextButton(
                        onClick = {
                            if (onMarkRead()) {
                                replyStatusIsError = false
                                replyStatusText = readDoneLabel
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("notif_mark_read_btn_${notif.key}"),
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(R.string.msg_mark_read), color = EmeraldPulse)
                    }
                }
                TextButton(
                    onClick = onOpen,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("notif_open_app_btn_${notif.key}"),
                ) {
                    Text(stringResource(R.string.open_app), color = AuroraCyan)
                }
            }
        }
    }
}
