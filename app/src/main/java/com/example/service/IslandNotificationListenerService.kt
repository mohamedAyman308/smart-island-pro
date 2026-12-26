package com.example.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.content.ComponentName
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.SmartIslandApp
import com.example.data.model.CallPhase
import com.example.data.model.CapturedNotification
import com.example.data.model.MessageThreadItem
import com.example.data.model.MissedCallRecord
import com.example.data.model.NotificationChannelApp
import com.example.data.model.NotificationReplyAction
import java.util.UUID

class IslandNotificationListenerService : NotificationListenerService() {

    private val coordinator by lazy {
        (application as SmartIslandApp).coordinator
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        coordinator.setListenerConnected(true)
        coordinator.mediaMonitor.attach(
            ComponentName(this, IslandNotificationListenerService::class.java)
        )
        coordinator.callMonitor.refreshRegistration()
        runCatching {
            activeNotifications?.forEach { sbn ->
                processNotification(sbn)
            }
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        coordinator.setListenerConnected(false)
        coordinator.mediaMonitor.detach()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return
        processNotification(sbn)
    }

    private fun processNotification(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val notif = sbn.notification ?: return

        if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        // Route native & VoIP Call and Missed Call notifications from ALL calling apps first
        if (isMissedCallNotification(sbn.packageName, notif)) {
            handleMissedCallNotification(sbn, notif)
            return
        }
        if (isActiveCallNotification(sbn.packageName, notif)) {
            handleActiveCallNotification(sbn, notif)
            return
        }

        val channelApp = classifyPackage(sbn.packageName, notif)
        if ((notif.flags and Notification.FLAG_ONGOING_EVENT) != 0 && channelApp == NotificationChannelApp.OTHER) {
            return
        }

        val extras = notif.extras ?: Bundle.EMPTY
        val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        val isGroup = extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false)
        val rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val rawText = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()

        val extractedMessages = extractThreadMessages(extras, fallbackSender = rawTitle, fallbackTimeMs = sbn.postTime)
        val sender = conversationTitle
            ?: rawTitle.takeIf { it.isNotBlank() }
            ?: extractedMessages.lastOrNull()?.sender?.takeIf { it.isNotBlank() }
            ?: resolveAppName(sbn.packageName)

        val displayMessage = when {
            extractedMessages.isNotEmpty() -> {
                val last = extractedMessages.last()
                if (isGroup && last.sender.isNotBlank() && last.sender != sender) {
                    "${last.sender}: ${last.text}"
                } else {
                    last.text
                }
            }
            rawText.isNotBlank() -> rawText
            else -> ""
        }

        if (sender.isBlank() && displayMessage.isBlank()) return

        val replyAction = extractReplyAction(notif)
        val markReadIntent = extractMarkReadIntent(notif)
        val isConversation = isGroup ||
            conversationTitle != null ||
            extractedMessages.isNotEmpty() ||
            notif.category == Notification.CATEGORY_MESSAGE ||
            channelApp == NotificationChannelApp.WHATSAPP ||
            channelApp == NotificationChannelApp.TELEGRAM ||
            channelApp == NotificationChannelApp.MESSAGING

        coordinator.onNotificationPosted(
            CapturedNotification(
                key = sbn.key,
                packageName = sbn.packageName,
                appName = resolveAppName(sbn.packageName),
                channel = channelApp,
                sender = sender,
                message = displayMessage,
                timestampMillis = sbn.postTime,
                contentIntent = notif.contentIntent,
                isConversation = isConversation,
                isGroupConversation = isGroup,
                conversationTitle = conversationTitle,
                recentMessages = extractedMessages.takeLast(6),
                replyAction = replyAction,
                markReadIntent = markReadIntent,
                isRead = false,
                unreadCount = 1,
            )
        )
        coordinator.mediaMonitor.refreshActiveSessions()
    }

    private fun extractThreadMessages(
        extras: Bundle,
        fallbackSender: String,
        fallbackTimeMs: Long,
    ): List<MessageThreadItem> {
        val rawMessages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)
        }
        val parsed = rawMessages?.mapNotNull { item ->
            val bundle = item as? Bundle ?: return@mapNotNull null
            val msgText = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
            if (msgText.isBlank()) return@mapNotNull null
            val personName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val p = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    bundle.getParcelable("sender_person", Person::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    bundle.getParcelable("sender_person")
                }
                p?.name?.toString()?.trim()
            } else {
                null
            }
            val senderName = personName
                ?: bundle.getCharSequence("sender")?.toString()?.trim()
                ?: fallbackSender
            val time = bundle.getLong("time", fallbackTimeMs).takeIf { it > 0L } ?: fallbackTimeMs
            MessageThreadItem(
                sender = senderName,
                text = msgText,
                timestampMillis = time,
            )
        }.orEmpty()

        if (parsed.isNotEmpty()) return parsed.takeLast(6)

        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
        if (!textLines.isNullOrEmpty()) {
            return textLines.mapNotNull { line ->
                val str = line?.toString()?.trim().orEmpty()
                if (str.isBlank()) null
                else MessageThreadItem(sender = fallbackSender, text = str, timestampMillis = fallbackTimeMs)
            }.takeLast(6)
        }
        return emptyList()
    }

    private fun extractReplyAction(notif: Notification): NotificationReplyAction? {
        val actions = notif.actions ?: return null
        for (action in actions) {
            val pi = action.actionIntent ?: continue
            val inputs = action.remoteInputs?.filterNotNull().orEmpty()
            if (inputs.isNotEmpty()) {
                val label = action.title?.toString()?.trim()?.takeIf { it.isNotEmpty() } ?: "Reply"
                return NotificationReplyAction(
                    actionIntent = pi,
                    remoteInputs = inputs,
                    label = label,
                )
            }
        }
        return null
    }

    private fun extractMarkReadIntent(notif: Notification): PendingIntent? {
        val actions = notif.actions ?: return null
        for (action in actions) {
            val pi = action.actionIntent ?: continue
            if (!action.remoteInputs.isNullOrEmpty()) continue
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                action.semanticAction == Notification.Action.SEMANTIC_ACTION_MARK_AS_READ
            ) {
                return pi
            }
            val label = action.title?.toString()?.trim()?.lowercase().orEmpty()
            if (label.contains("mark as read") ||
                label.contains("mark read") ||
                label == "read" ||
                label.contains("تمت القراءة") ||
                label.contains("تحديد كمقروء")
            ) {
                return pi
            }
        }
        return null
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn != null) {
            coordinator.onNotificationRemoved(sbn.key)
            coordinator.callMonitor.onCallNotificationRemoved(sbn.key)
        }
    }

    private fun isMissedCallNotification(pkg: String, notif: Notification): Boolean {
        if (notif.category == Notification.CATEGORY_MISSED_CALL) return true
        val ongoing = (notif.flags and Notification.FLAG_ONGOING_EVENT) != 0
        if (ongoing) return false

        val extras = notif.extras ?: return false
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().lowercase()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().lowercase()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty().lowercase()
        val combined = "$title $text $subText"

        val hasExactVoipMissedPhrase =
            combined.contains("missed voice call") ||
                combined.contains("missed video call") ||
                combined.contains("missed group call") ||
                combined.contains("missed audio call") ||
                combined.contains("مكالمة فائتة") ||
                combined.contains("مكالمة صوتية فائتة") ||
                combined.contains("مكالمة فيديو فائتة") ||
                combined.contains("لم يتم الرد على مكالمة")

        if (hasExactVoipMissedPhrase) return true

        val isKnownCallingSource = isDialerPackage(pkg) || isVoipCallPackage(pkg)
        return isKnownCallingSource && (
            combined.contains("missed") ||
                combined.contains("unanswered") ||
                combined.contains("فائتة")
            )
    }

    private fun isActiveCallNotification(pkg: String, notif: Notification): Boolean {
        if (notif.category == Notification.CATEGORY_CALL) return true
        val extras = notif.extras ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            extras.containsKey(Notification.EXTRA_CALL_TYPE)
        ) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            extras.containsKey(Notification.EXTRA_CALL_PERSON)
        ) {
            return true
        }

        val ongoing = (notif.flags and Notification.FLAG_ONGOING_EVENT) != 0
        val hasFullScreenCallIntent = notif.fullScreenIntent != null
        val usesChronometer = extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)
        val actionsText = notif.actions
            ?.mapNotNull { it.title?.toString()?.lowercase() }
            ?.joinToString(" ")
            .orEmpty()
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().lowercase()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().lowercase()
        val combined = "$title $text $actionsText"

        val hasCallAction =
            actionsText.contains("hang up") ||
                actionsText.contains("end call") ||
                actionsText.contains("decline") ||
                actionsText.contains("reject") ||
                actionsText.contains("answer") ||
                actionsText.contains("mute") ||
                actionsText.contains("speaker") ||
                actionsText.contains("إنهاء") ||
                actionsText.contains("رفض") ||
                actionsText.contains("رد") ||
                actionsText.contains("كتم")

        if (ongoing && isDialerPackage(pkg)) return true
        if ((ongoing || hasFullScreenCallIntent) && isVoipCallPackage(pkg)) {
            if (usesChronometer || hasCallAction ||
                combined.contains("call") ||
                combined.contains("calling") ||
                combined.contains("ringing") ||
                combined.contains("meeting") ||
                combined.contains("huddle") ||
                combined.contains("مكالمة") ||
                combined.contains("يتصل") ||
                combined.contains("جارية")
            ) {
                return true
            }
        }
        if (ongoing && usesChronometer && hasCallAction) return true
        if (hasFullScreenCallIntent && hasCallAction) return true
        return false
    }

    private fun handleActiveCallNotification(sbn: StatusBarNotification, notif: Notification) {
        val extras = notif.extras
        val (callerName, phoneNumber) = extractCallerIdentity(extras)
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().lowercase()
        val actionsList = notif.actions?.toList().orEmpty()
        val actionsText = actionsList
            .mapNotNull { it.title?.toString()?.lowercase() }
            .joinToString(" ")

        var answerIntent: android.app.PendingIntent? = null
        var declineOrEndIntent: android.app.PendingIntent? = null
        for (action in actionsList) {
            val label = action.title?.toString()?.lowercase()?.trim().orEmpty()
            val pi = action.actionIntent ?: continue
            val isAnswerLabel = label.contains("answer") ||
                label.contains("accept") ||
                label.contains("pick up") ||
                label.contains("join") ||
                label == "رد" ||
                label.contains("قبول") ||
                label.contains("الرد")
            val isDeclineOrEndLabel = label.contains("decline") ||
                label.contains("reject") ||
                label.contains("dismiss") ||
                label.contains("hang up") ||
                label.contains("hangup") ||
                label.contains("end call") ||
                label.contains("leave") ||
                label == "end" ||
                label.contains("رفض") ||
                label.contains("إنهاء") ||
                label.contains("إغلاق")
            if (isAnswerLabel && answerIntent == null) {
                answerIntent = pi
            } else if (isDeclineOrEndLabel && declineOrEndIntent == null) {
                declineOrEndIntent = pi
            }
        }

        val phase = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                extras?.containsKey(Notification.EXTRA_CALL_TYPE) == true -> {
                when (extras.getInt(Notification.EXTRA_CALL_TYPE)) {
                    Notification.CallStyle.CALL_TYPE_ONGOING -> CallPhase.ONGOING
                    Notification.CallStyle.CALL_TYPE_INCOMING,
                    Notification.CallStyle.CALL_TYPE_SCREENING -> CallPhase.INCOMING
                    else -> if (extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)) {
                        CallPhase.ONGOING
                    } else {
                        CallPhase.INCOMING
                    }
                }
            }
            extras?.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false) == true -> CallPhase.ONGOING
            answerIntent != null -> CallPhase.INCOMING
            actionsText.contains("answer") || actionsText.contains("accept") || actionsText.contains("رد") ->
                CallPhase.INCOMING
            text.contains("incoming") || text.contains("ringing") || text.contains("calling you") ||
                text.contains("واردة") || text.contains("يتصل بك") -> CallPhase.INCOMING
            text.contains("ongoing") || text.contains("active") || text.contains("in call") ||
                text.contains("connected") || text.contains("جارية") -> CallPhase.ONGOING
            notif.fullScreenIntent != null -> CallPhase.INCOMING
            else -> CallPhase.ONGOING
        }

        val startedAt = if (notif.`when` > 0L) notif.`when` else sbn.postTime
        coordinator.callMonitor.onCallNotificationPosted(
            key = sbn.key,
            packageName = sbn.packageName,
            sourceAppName = resolveAppName(sbn.packageName),
            phase = phase,
            callerName = callerName,
            phoneNumber = phoneNumber,
            startedAtMillis = startedAt,
            contentIntent = notif.contentIntent,
            answerIntent = answerIntent,
            declineOrEndIntent = declineOrEndIntent,
        )
    }

    private fun handleMissedCallNotification(sbn: StatusBarNotification, notif: Notification) {
        val (callerName, phoneNumber) = extractCallerIdentity(notif.extras)
        val record = MissedCallRecord(
            id = "${sbn.key}_${sbn.postTime}_${UUID.randomUUID()}",
            callerName = callerName,
            phoneNumber = phoneNumber,
            packageName = sbn.packageName,
            sourceAppName = resolveAppName(sbn.packageName),
            timestampMillis = sbn.postTime,
        )
        coordinator.onMissedCallCaptured(record)
    }

    private fun extractCallerIdentity(extras: Bundle?): Pair<String?, String?> {
        if (extras == null) return null to null

        var personName: String? = null
        var personNumber: String? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val callPerson: Person? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(Notification.EXTRA_CALL_PERSON, Person::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable(Notification.EXTRA_CALL_PERSON)
            }
            val personList: ArrayList<Person>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelableArrayList(Notification.EXTRA_PEOPLE_LIST, Person::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelableArrayList(Notification.EXTRA_PEOPLE_LIST)
            }
            val person = callPerson ?: personList?.firstOrNull()
            personName = person?.name?.toString()?.trim()?.takeIf { it.isNotBlank() }
            personNumber = parseTelUri(person?.uri)
        }

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()?.trim()

        val resolvedNumber = personNumber
            ?: extractPhoneLikeText(text)
            ?: extractPhoneLikeText(title)

        val resolvedName = personName
            ?: conversationTitle?.takeIf { it.isNotBlank() && !isGenericCallHeader(it) }
            ?: title?.takeIf { it.isNotBlank() && !isGenericCallHeader(it) }
            ?: text?.takeIf { it.isNotBlank() && !isGenericCallHeader(it) }

        return resolvedName to resolvedNumber
    }

    private fun parseTelUri(uriString: String?): String? {
        if (uriString.isNullOrBlank()) return null
        return runCatching {
            val parsed = Uri.parse(uriString)
            if (parsed.scheme.equals("tel", ignoreCase = true)) {
                parsed.schemeSpecificPart?.trim()?.takeIf { it.isNotBlank() }
            } else {
                null
            }
        }.getOrNull()
    }

    private fun extractPhoneLikeText(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val match = PHONE_REGEX.find(raw)?.value?.trim() ?: return null
        val digits = match.count { it.isDigit() }
        return if (digits >= 4) match else null
    }

    private fun isGenericCallHeader(value: String): Boolean {
        val lower = value.lowercase()
        return lower == "missed call" ||
            lower == "missed voice call" ||
            lower == "missed video call" ||
            lower == "incoming call" ||
            lower == "ongoing call" ||
            lower == "voice call" ||
            lower == "video call" ||
            lower == "مكالمة فائتة" ||
            lower == "مكالمة صوتية فائتة" ||
            lower == "مكالمة فيديو فائتة" ||
            lower == "مكالمة واردة" ||
            lower == "مكالمة جارية"
    }

    private fun resolveAppName(pkg: String): String {
        KNOWN_APP_NAMES[pkg]?.let { return it }
        return runCatching {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrElse {
            pkg.substringAfterLast('.').replaceFirstChar { ch -> ch.uppercase() }
        }
    }

    private fun isDialerPackage(pkg: String): Boolean {
        return pkg == "com.google.android.dialer" ||
            pkg == "com.android.dialer" ||
            pkg == "com.android.server.telecom" ||
            pkg == "com.samsung.android.incallui" ||
            pkg == "com.lenovo.ideafriend" ||
            pkg.contains("dialer") ||
            pkg.contains("telecom")
    }

    private fun isVoipCallPackage(pkg: String): Boolean {
        return pkg in KNOWN_VOIP_PACKAGES ||
            pkg.contains("call") ||
            pkg.contains("meet") ||
            pkg.contains("zoom") ||
            pkg.contains("voip")
    }

    private fun classifyPackage(pkg: String, notif: Notification): NotificationChannelApp {
        return when {
            pkg == "com.whatsapp" || pkg == "com.whatsapp.w4b" -> NotificationChannelApp.WHATSAPP
            pkg == "org.telegram.messenger" ||
                pkg == "org.telegram.messenger.web" ||
                pkg == "org.thunderdog.challegram" -> NotificationChannelApp.TELEGRAM
            pkg == "com.twitter.android" || pkg == "com.twitter.android.lite" -> NotificationChannelApp.X
            pkg in KNOWN_MESSAGING_PACKAGES || notif.category == Notification.CATEGORY_MESSAGE -> NotificationChannelApp.MESSAGING
            else -> NotificationChannelApp.OTHER
        }
    }

    companion object {
        private val PHONE_REGEX = Regex("""\+?[0-9][0-9\s\-\(\)]{3,18}[0-9]""")

        private val KNOWN_MESSAGING_PACKAGES = setOf(
            "com.google.android.apps.messaging",
            "com.android.mms",
            "com.samsung.android.messaging",
            "com.facebook.orca",
            "com.facebook.mlite",
            "org.thoughtcrime.securesms",
            "com.viber.voip",
            "com.discord",
            "com.Slack",
            "com.instagram.android",
            "com.snapchat.android",
            "jp.naver.line.android",
            "com.kakao.talk",
            "com.tencent.mm",
            "com.imo.android.imoim",
            "im.botim.messenger",
            "com.microsoft.teams",
        )

        private val KNOWN_VOIP_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "org.thunderdog.challegram",
            "com.facebook.orca",
            "com.facebook.mlite",
            "com.google.android.apps.tachyon",
            "com.google.android.apps.meetings",
            "us.zoom.videomeetings",
            "com.microsoft.teams",
            "com.discord",
            "com.viber.voip",
            "org.thoughtcrime.securesms",
            "com.imo.android.imoim",
            "im.botim.messenger",
            "com.skype.raider",
            "com.snapchat.android",
            "jp.naver.line.android",
            "com.kakao.talk",
            "com.tencent.mm",
            "com.Slack",
        )

        private val KNOWN_APP_NAMES = mapOf(
            "com.google.android.dialer" to "Phone",
            "com.android.dialer" to "Phone",
            "com.android.server.telecom" to "Phone",
            "com.samsung.android.incallui" to "Phone",
            "com.lenovo.ideafriend" to "Phone",
            "com.whatsapp" to "WhatsApp",
            "com.whatsapp.w4b" to "WhatsApp Business",
            "org.telegram.messenger" to "Telegram",
            "org.telegram.messenger.web" to "Telegram",
            "org.thunderdog.challegram" to "Telegram X",
            "com.twitter.android" to "X",
            "com.twitter.android.lite" to "X Lite",
            "com.google.android.apps.messaging" to "Messages",
            "com.android.mms" to "Messages",
            "com.samsung.android.messaging" to "Messages",
            "com.instagram.android" to "Instagram",
            "com.facebook.orca" to "Messenger",
            "com.facebook.mlite" to "Messenger Lite",
            "com.google.android.apps.tachyon" to "Google Meet",
            "com.google.android.apps.meetings" to "Google Meet",
            "us.zoom.videomeetings" to "Zoom",
            "com.microsoft.teams" to "Microsoft Teams",
            "com.discord" to "Discord",
            "com.viber.voip" to "Viber",
            "org.thoughtcrime.securesms" to "Signal",
            "com.imo.android.imoim" to "imo",
            "im.botim.messenger" to "Botim",
            "com.skype.raider" to "Skype",
            "com.snapchat.android" to "Snapchat",
            "jp.naver.line.android" to "LINE",
            "com.kakao.talk" to "KakaoTalk",
            "com.tencent.mm" to "WeChat",
            "com.Slack" to "Slack",
        )
    }
}
