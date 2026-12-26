package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PhoneMissed
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CallPhase
import com.example.data.model.CallUiState
import com.example.data.model.MissedCallRecord
import com.example.ui.components.IncomingCallPulseIcon
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PermissionStatusSnapshot
import java.text.DateFormat
import java.util.Date

@Composable
fun CallCenterScreen(
    callState: CallUiState,
    missedCalls: List<MissedCallRecord>,
    permissions: PermissionStatusSnapshot,
    isWideLayout: Boolean,
    onOpenActiveCallOrPhone: () -> Boolean,
    onOpenCallAppOrDial: (String?, String?) -> Boolean,
    onGrantPhoneState: () -> Unit,
    onGrantAnswerCalls: () -> Unit = {},
    onRequestDefaultDialer: () -> Unit = {},
    onGrantNotificationListener: () -> Unit,
    onRemoveMissedCall: (String) -> Unit,
    onClearMissedCalls: () -> Unit,
) {
    val context = LocalContext.current
    val phoneUnavailableText = stringResource(R.string.call_phone_unavailable)

    val launchPhoneOrToast: (Boolean) -> Unit = { launched ->
        if (!launched) {
            Toast.makeText(context, phoneUnavailableText, Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.calls_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(stringResource(R.string.calls_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = { launchPhoneOrToast(onOpenCallAppOrDial(null, null)) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = IslandPureBlack),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(48.dp).testTag("open_phone_app_top_btn"),
                ) {
                    Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.call_open_phone_app), fontWeight = FontWeight.Bold)
                }
            }
        }

        // All Calling Apps Coverage Strip
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.call_all_apps_badge), style = MaterialTheme.typography.labelLarge, color = AuroraCyan)
                        Text(stringResource(R.string.call_all_apps_list), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        // Row 1: Live Call Hero Card + Privacy/Permissions Card (2-column on wide screens)
        item {
            if (isWideLayout) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ActiveCallCard(
                        callState = callState,
                        onOpenActiveCallOrPhone = { launchPhoneOrToast(onOpenActiveCallOrPhone()) },
                        modifier = Modifier.weight(1f),
                    )
                    CallPermissionsAndPrivacyCard(
                        permissions = permissions,
                        onGrantPhoneState = onGrantPhoneState,
                        onGrantAnswerCalls = onGrantAnswerCalls,
                        onRequestDefaultDialer = onRequestDefaultDialer,
                        onGrantNotificationListener = onGrantNotificationListener,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ActiveCallCard(
                        callState = callState,
                        onOpenActiveCallOrPhone = { launchPhoneOrToast(onOpenActiveCallOrPhone()) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    CallPermissionsAndPrivacyCard(
                        permissions = permissions,
                        onGrantPhoneState = onGrantPhoneState,
                        onGrantAnswerCalls = onGrantAnswerCalls,
                        onRequestDefaultDialer = onRequestDefaultDialer,
                        onGrantNotificationListener = onGrantNotificationListener,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Missed Calls Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.call_missed_section), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                if (missedCalls.isNotEmpty()) {
                    TextButton(
                        onClick = onClearMissedCalls,
                        modifier = Modifier.testTag("clear_missed_calls_btn"),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = LiveCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.call_clear_missed), color = LiveCoral)
                    }
                }
            }
        }

        if (missedCalls.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.PhoneMissed, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(36.dp))
                        Text(stringResource(R.string.call_missed_empty), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        } else {
            items(missedCalls, key = { it.id }) { record ->
                MissedCallRowCard(
                    record = record,
                    onAction = { launchPhoneOrToast(onOpenCallAppOrDial(record.packageName, record.phoneNumber)) },
                    onDismiss = { onRemoveMissedCall(record.id) },
                )
            }
        }
    }
}

@Composable
private fun ActiveCallCard(
    callState: CallUiState,
    onOpenActiveCallOrPhone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when (callState.phase) {
        CallPhase.INCOMING, CallPhase.ONGOING -> EmeraldPulse
        CallPhase.IDLE -> AuroraCyan
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            1.dp,
            if (callState.phase != CallPhase.IDLE) accent.copy(alpha = 0.6f) else HairlineBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    when (callState.phase) {
                        CallPhase.INCOMING -> IncomingCallPulseIcon(size = 48.dp)
                        CallPhase.ONGOING -> Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(EmeraldPulse.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(26.dp))
                        }
                        CallPhase.IDLE -> Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AuroraCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        val phaseText = when (callState.phase) {
                            CallPhase.INCOMING -> stringResource(R.string.call_status_incoming)
                            CallPhase.ONGOING -> stringResource(R.string.call_status_ongoing)
                            CallPhase.IDLE -> stringResource(R.string.call_status_idle)
                        }
                        val statusWithApp = if (callState.phase != CallPhase.IDLE && !callState.sourceAppName.isNullOrBlank()) {
                            "$phaseText • ${callState.sourceAppName}"
                        } else phaseText
                        Text(
                            text = statusWithApp,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                        Text(
                            text = if (callState.phase == CallPhase.IDLE) {
                                stringResource(R.string.call_source_system)
                            } else {
                                callState.callerName ?: callState.phoneNumber ?: stringResource(R.string.call_unknown_caller)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (callState.phase != CallPhase.IDLE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = callState.phoneNumber ?: stringResource(R.string.call_number_unavailable),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 14.sp,
                            color = TextPrimary,
                        )
                        callState.sourceAppName?.takeIf { it.isNotBlank() }?.let { appName ->
                            Text(
                                text = appName,
                                style = MaterialTheme.typography.labelMedium,
                                color = AuroraCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (callState.phase == CallPhase.ONGOING) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(stringResource(R.string.call_duration_label), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = formatDurationMs(callState.durationMs),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = EmeraldPulse,
                                modifier = Modifier.testTag("ongoing_call_duration"),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onOpenActiveCallOrPhone,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (callState.phase != CallPhase.IDLE) EmeraldPulse else ObsidianSurfaceElevated,
                    contentColor = if (callState.phase != CallPhase.IDLE) IslandPureBlack else TextPrimary,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("active_call_phone_btn"),
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        callState.phase == CallPhase.ONGOING -> stringResource(R.string.call_return_to_call)
                        !callState.sourceAppName.isNullOrBlank() && callState.sourceAppName != "Phone" ->
                            stringResource(R.string.call_open_source_app, callState.sourceAppName)
                        else -> stringResource(R.string.call_open_phone_app)
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CallPermissionsAndPrivacyCard(
    permissions: PermissionStatusSnapshot,
    onGrantPhoneState: () -> Unit,
    onGrantAnswerCalls: () -> Unit,
    onRequestDefaultDialer: () -> Unit,
    onGrantNotificationListener: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldPulse)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.call_privacy_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Text(stringResource(R.string.call_privacy_desc), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(stringResource(R.string.call_island_controls_hint), style = MaterialTheme.typography.labelMedium, color = AuroraCyan)

            PermissionStatusRow(
                icon = Icons.Rounded.Security,
                title = stringResource(R.string.perm_phone_state_title),
                granted = permissions.phoneStateGranted,
                onAction = onGrantPhoneState,
                testTag = "call_perm_phone_btn",
            )
            PermissionStatusRow(
                icon = Icons.Rounded.Call,
                title = stringResource(R.string.perm_answer_calls_title),
                granted = permissions.answerCallsGranted,
                onAction = onGrantAnswerCalls,
                testTag = "call_perm_answer_btn",
            )
            if (permissions.defaultDialerAvailable) {
                PermissionStatusRow(
                    icon = Icons.Rounded.Dialpad,
                    title = stringResource(R.string.perm_default_dialer_title),
                    granted = permissions.defaultDialerGranted,
                    onAction = onRequestDefaultDialer,
                    testTag = "call_perm_dialer_btn",
                )
            }
            PermissionStatusRow(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.perm_notif_listener_title),
                granted = permissions.notificationListenerGranted,
                onAction = onGrantNotificationListener,
                testTag = "call_perm_listener_btn",
            )
        }
    }
}

@Composable
private fun PermissionStatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    granted: Boolean,
    onAction: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = if (granted) EmeraldPulse else SolarAmber, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        if (granted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.status_granted), style = MaterialTheme.typography.labelMedium, color = EmeraldPulse)
            }
        } else {
            OutlinedButton(
                onClick = onAction,
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp).testTag(testTag),
            ) {
                Text(stringResource(R.string.grant_now), color = AuroraCyan, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MissedCallRowCard(
    record: MissedCallRecord,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
) {
    val timeText = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(record.timestampMillis))

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth().testTag("missed_call_card_${record.id}"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(LiveCoral.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.PhoneMissed, contentDescription = null, tint = LiveCoral, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = record.callerName ?: record.phoneNumber ?: stringResource(R.string.call_unknown_caller),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!record.phoneNumber.isNullOrBlank()) {
                        Text(
                            text = record.phoneNumber,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = AuroraCyan,
                        )
                    }
                    val meta = if (record.sourceAppName.isNotBlank()) {
                        "${record.sourceAppName} • $timeText"
                    } else timeText
                    Text(
                        text = meta,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = TextSecondary,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onAction,
                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    val actionLabel = if (record.phoneNumber.isNullOrBlank() && record.sourceAppName.isNotBlank() && record.sourceAppName != "Phone") {
                        stringResource(R.string.call_open_source_app, record.sourceAppName)
                    } else {
                        stringResource(R.string.call_dial_back)
                    }
                    Text(actionLabel, color = EmeraldPulse)
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                }
            }
        }
    }
}
