package com.example

import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CapturedNotification
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.MessageThreadItem
import com.example.data.model.NotificationChannelApp
import com.example.data.model.NotificationReplyAction
import com.example.data.model.ReplyDispatchResult
import com.example.data.repository.IslandHudSnapshot
import com.example.ui.components.DynamicIslandPill
import com.example.ui.screens.NotificationsScreen
import com.example.ui.theme.SmartIslandTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h1280dp")
class SmartMessagesTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun pumpMainUntil(timeoutMs: Long = 2_000L, predicate: () -> Boolean) {
        val start = System.currentTimeMillis()
        while (!predicate() && System.currentTimeMillis() - start < timeoutMs) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(15L)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `coordinator executes real RemoteInput reply and never simulates read or reply without intents`() {
        val app = ApplicationProvider.getApplicationContext<SmartIslandApp>()
        val coordinator = app.coordinator
        coordinator.clearNotifications()

        val realReplyIntent = PendingIntent.getBroadcast(
            app,
            101,
            Intent("com.example.TEST_REPLY"),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val realReadIntent = PendingIntent.getBroadcast(
            app,
            102,
            Intent("com.example.TEST_READ"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val remoteInput = RemoteInput.Builder("key_text_reply").setLabel("Reply").build()

        val repliableMsg = CapturedNotification(
            key = "msg_repliable",
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            channel = NotificationChannelApp.WHATSAPP,
            sender = "Sara Ali",
            message = "Are we ready for the match?",
            timestampMillis = 1_700_000_000_000L,
            replyAction = NotificationReplyAction(
                actionIntent = realReplyIntent,
                remoteInputs = listOf(remoteInput),
                label = "Reply",
            ),
            markReadIntent = realReadIntent,
        )

        val plainMsg = CapturedNotification(
            key = "msg_plain",
            packageName = "com.twitter.android",
            appName = "X",
            channel = NotificationChannelApp.X,
            sender = "News Feed",
            message = "Breaking headline alert",
            timestampMillis = 1_700_000_010_000L,
            replyAction = null,
            markReadIntent = null,
        )

        coordinator.onNotificationPosted(repliableMsg)
        coordinator.onNotificationPosted(plainMsg)

        // Blank reply rejected honestly
        assertEquals(ReplyDispatchResult.EmptyText, coordinator.sendInlineReply("msg_repliable", "   "))

        // Plain message without RemoteInput returns Unsupported (never simulated)
        assertEquals(ReplyDispatchResult.Unsupported, coordinator.sendInlineReply("msg_plain", "Hello"))
        assertFalse(coordinator.markMessageAsRead("msg_plain"))

        // Real RemoteInput action succeeds, appends sender reply, and marks thread read
        val sentResult = coordinator.sendInlineReply("msg_repliable", "On my way!")
        assertEquals(ReplyDispatchResult.Sent, sentResult)
        val updatedRepliable = coordinator.notifications.value.first { it.key == "msg_repliable" }
        assertTrue(updatedRepliable.isRead)
        assertTrue(updatedRepliable.recentMessages.any { it.text == "On my way!" })

        // Re-post unread message to verify real markReadIntent path
        coordinator.onNotificationPosted(repliableMsg.copy(key = "msg_repliable_2"))
        assertTrue(coordinator.markMessageAsRead("msg_repliable_2"))
        val marked = coordinator.notifications.value.first { it.key == "msg_repliable_2" }
        assertTrue(marked.isRead)

        // Pin sender persists into pinnedSenders flow
        coordinator.togglePinSender(repliableMsg.senderPinKey)
        pumpMainUntil { repliableMsg.senderPinKey in coordinator.pinnedSenders.value }
        assertTrue(repliableMsg.senderPinKey in coordinator.pinnedSenders.value)
    }

    @Test
    fun `smart messages screen filters searches prioritizes pinned senders and hides composer when unsupported`() {
        val dummyIntent = PendingIntent.getBroadcast(
            ApplicationProvider.getApplicationContext(),
            201,
            Intent("com.example.TEST_ACTION"),
            PendingIntent.FLAG_MUTABLE,
        )
        val remoteInput = RemoteInput.Builder("reply_key").build()

        val notif1 = CapturedNotification(
            key = "n_1",
            packageName = "com.google.android.apps.messaging",
            appName = "Messages",
            channel = NotificationChannelApp.MESSAGING,
            sender = "Omar Family",
            message = "See you at dinner!",
            timestampMillis = 1_700_000_000_000L,
            isGroupConversation = true,
            recentMessages = listOf(
                MessageThreadItem("Omar", "Bringing dessert", 1_699_999_990_000L),
                MessageThreadItem("Hana", "See you at dinner!", 1_700_000_000_000L),
            ),
            replyAction = NotificationReplyAction(dummyIntent, listOf(remoteInput), "Reply"),
            markReadIntent = dummyIntent,
            unreadCount = 2,
        )
        val notif2 = CapturedNotification(
            key = "n_2",
            packageName = "org.telegram.messenger",
            appName = "Telegram",
            channel = NotificationChannelApp.TELEGRAM,
            sender = "Dev Updates",
            message = "Build #42 green",
            timestampMillis = 1_700_000_050_000L,
            replyAction = null, // No reply action
            markReadIntent = null, // No mark-read intent
            unreadCount = 1,
        )

        var lastReplyPair: Pair<String, String>? = null
        var markedKey: String? = null
        var toggledPinKey: String? = null

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                NotificationsScreen(
                    notifications = listOf(notif1, notif2),
                    pinnedSenders = setOf(notif1.senderPinKey),
                    listenerGranted = true,
                    onOpenListenerSettings = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onClearAll = {},
                    onTogglePinSender = { toggledPinKey = it },
                    onSendReply = { notif, txt ->
                        lastReplyPair = notif.key to txt
                        ReplyDispatchResult.Sent
                    },
                    onMarkRead = { notif ->
                        markedKey = notif.key
                        true
                    },
                )
            }
        }

        // Unread badge visible (2 + 1 = 3)
        composeRule.onNodeWithTag("notif_unread_badge").assertIsDisplayed()
        composeRule.onNodeWithText("3 unread").assertIsDisplayed()

        // Repliable notif1 shows composer & mark read; notif2 without intents must NOT
        composeRule.onNodeWithTag("notif_list").performScrollToNode(hasTestTag("notif_card_n_1"))
        composeRule.onNodeWithTag("notif_reply_section_n_1").assertIsDisplayed()
        composeRule.onNodeWithTag("notif_mark_read_btn_n_1").assertIsDisplayed()
        composeRule.onAllNodesWithTag("notif_reply_section_n_2").assertCountEquals(0)
        composeRule.onAllNodesWithTag("notif_mark_read_btn_n_2").assertCountEquals(0)

        // Thread messages displayed
        composeRule.onNodeWithText("Bringing dessert", substring = true).assertIsDisplayed()

        // Send quick reply via typed input
        composeRule.onNodeWithTag("notif_reply_input_n_1").performTextInput("Will be there")
        composeRule.onNodeWithTag("notif_reply_send_btn_n_1").performClick()
        assertEquals("n_1" to "Will be there", lastReplyPair)

        // Tap Mark Read
        composeRule.onNodeWithTag("notif_mark_read_btn_n_1").performClick()
        assertEquals("n_1", markedKey)

        // Tap Pin button
        composeRule.onNodeWithTag("notif_pin_btn_n_1").performClick()
        assertEquals(notif1.senderPinKey, toggledPinKey)

        // Filter by Telegram hides notif1 and leaves notif2
        composeRule.onNodeWithTag("notif_filter_telegram").performClick()
        composeRule.onAllNodesWithTag("notif_card_n_1").assertCountEquals(0)
        composeRule.onNodeWithTag("notif_card_n_2").assertIsDisplayed()
    }

    @Test
    fun `dynamic island notification mode shows messaging thread and dispatches quick reply and mark read`() {
        val dummyIntent = PendingIntent.getBroadcast(
            ApplicationProvider.getApplicationContext(),
            301,
            Intent("com.example.TEST_ISLAND_REPLY"),
            PendingIntent.FLAG_MUTABLE,
        )
        val remoteInput = RemoteInput.Builder("reply_key").build()

        val msg = CapturedNotification(
            key = "island_msg_1",
            packageName = "com.google.android.apps.messaging",
            appName = "Messages",
            channel = NotificationChannelApp.MESSAGING,
            sender = "Tariq",
            message = "Match starts in 10 min",
            timestampMillis = 1_700_000_000_000L,
            recentMessages = listOf(
                MessageThreadItem("Tariq", "Are you joining?", 1_699_999_900_000L),
                MessageThreadItem("Tariq", "Match starts in 10 min", 1_700_000_000_000L),
            ),
            replyAction = NotificationReplyAction(dummyIntent, listOf(remoteInput), "Reply"),
            markReadIntent = dummyIntent,
            unreadCount = 2,
        )

        var quickRepliedText: String? = null
        var markedRead = false

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                DynamicIslandPill(
                    snapshot = IslandHudSnapshot(
                        activeMode = IslandCapsuleMode.NOTIFICATION,
                        isExpanded = true,
                        latestNotification = msg,
                        pinnedSenders = setOf(msg.senderPinKey),
                    ),
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = {},
                    onQuickReplyNotification = { _, text ->
                        quickRepliedText = text
                        ReplyDispatchResult.Sent
                    },
                    onMarkReadNotification = {
                        markedRead = true
                        true
                    },
                )
            }
        }

        composeRule.onNodeWithText("Tariq").assertIsDisplayed()
        composeRule.onNodeWithTag("island_notif_quick_reply_0").performClick()
        assertEquals("OK", quickRepliedText)

        composeRule.onNodeWithTag("island_notif_mark_read_btn").performClick()
        assertTrue(markedRead)
    }
}
