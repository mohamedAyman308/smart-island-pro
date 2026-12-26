package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CountdownTimerState
import com.example.data.model.QuickReminder
import com.example.data.model.ScheduleEvent
import com.example.data.model.SleepTimerState
import com.example.data.model.StopwatchState
import com.example.ui.components.formatCountdownMs
import com.example.ui.components.formatStopwatchMs
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.ElectricViolet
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuickToolsScreen(
    stopwatch: StopwatchState,
    countdown: CountdownTimerState,
    sleepTimer: SleepTimerState,
    reminders: List<QuickReminder>,
    scheduleEvents: List<ScheduleEvent>,
    isWideLayout: Boolean,
    onToggleStopwatch: () -> Unit,
    onLapStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onSetCountdownDuration: (Long) -> Unit,
    onToggleCountdown: () -> Unit,
    onResetCountdown: () -> Unit,
    onSetSleepDuration: (Int) -> Unit,
    onToggleSleepTimer: () -> Unit,
    onResetSleepTimer: () -> Unit,
    onAddReminder: (String, Int) -> Unit,
    onRemoveReminder: (String) -> Unit,
    onAddScheduleEvent: (String, String) -> Unit,
    onRemoveScheduleEvent: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(stringResource(R.string.tools_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(stringResource(R.string.tools_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }

        // Row 1: Live Digital Clock + Stopwatch
        item {
            if (isWideLayout) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DigitalClockCard(modifier = Modifier.weight(1f))
                    StopwatchCard(
                        stopwatch = stopwatch,
                        onToggle = onToggleStopwatch,
                        onLap = onLapStopwatch,
                        onReset = onResetStopwatch,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DigitalClockCard(modifier = Modifier.fillMaxWidth())
                    StopwatchCard(
                        stopwatch = stopwatch,
                        onToggle = onToggleStopwatch,
                        onLap = onLapStopwatch,
                        onReset = onResetStopwatch,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Row 2: Countdown Timer + Sleep Timer
        item {
            if (isWideLayout) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    CountdownTimerCard(
                        countdown = countdown,
                        onSetDuration = onSetCountdownDuration,
                        onToggle = onToggleCountdown,
                        onReset = onResetCountdown,
                        modifier = Modifier.weight(1f),
                    )
                    SleepTimerCard(
                        sleepTimer = sleepTimer,
                        onSetMinutes = onSetSleepDuration,
                        onToggle = onToggleSleepTimer,
                        onReset = onResetSleepTimer,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CountdownTimerCard(
                        countdown = countdown,
                        onSetDuration = onSetCountdownDuration,
                        onToggle = onToggleCountdown,
                        onReset = onResetCountdown,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SleepTimerCard(
                        sleepTimer = sleepTimer,
                        onSetMinutes = onSetSleepDuration,
                        onToggle = onToggleSleepTimer,
                        onReset = onResetSleepTimer,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Row 3: Reminders + Upcoming Events
        item {
            if (isWideLayout) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    RemindersCard(
                        reminders = reminders,
                        onAdd = onAddReminder,
                        onRemove = onRemoveReminder,
                        modifier = Modifier.weight(1f),
                    )
                    UpcomingEventsCard(
                        events = scheduleEvents,
                        onAdd = onAddScheduleEvent,
                        onRemove = onRemoveScheduleEvent,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    RemindersCard(
                        reminders = reminders,
                        onAdd = onAddReminder,
                        onRemove = onRemoveReminder,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    UpcomingEventsCard(
                        events = scheduleEvents,
                        onAdd = onAddScheduleEvent,
                        onRemove = onRemoveScheduleEvent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DigitalClockCard(modifier: Modifier = Modifier) {
    var nowMs by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    val timeText = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(nowMs))
    val dateText = SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault()).format(Date(nowMs))

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AuroraCyan)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tool_clock), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Text(
                text = timeText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                color = TextPrimary,
                modifier = Modifier.testTag("live_digital_clock"),
            )
            Text(dateText, style = MaterialTheme.typography.bodyLarge, color = AuroraCyan)
        }
    }
}

@Composable
private fun StopwatchCard(
    stopwatch: StopwatchState,
    onToggle: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = AuroraCyan)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tool_stopwatch), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Text(
                text = formatStopwatchMs(stopwatch.elapsedMs),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                color = TextPrimary,
                modifier = Modifier.testTag("stopwatch_readout"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onToggle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (stopwatch.isRunning) SolarAmber else AuroraCyan,
                        contentColor = IslandPureBlack,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("stopwatch_toggle_btn"),
                ) {
                    Icon(if (stopwatch.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(if (stopwatch.isRunning) R.string.pause else R.string.start), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onLap,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = stringResource(R.string.lap), tint = TextPrimary)
                }
                OutlinedButton(
                    onClick = onReset,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp).testTag("stopwatch_reset_btn"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.reset), tint = TextSecondary)
                }
            }
            if (stopwatch.laps.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    stopwatch.laps.take(3).forEachIndexed { idx, lapMs ->
                        Text(
                            text = "#${stopwatch.laps.size - idx}  ${formatStopwatchMs(lapMs)}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountdownTimerCard(
    countdown: CountdownTimerState,
    onSetDuration: (Long) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = if (countdown.totalDurationMs > 0L) {
        (countdown.remainingMs.toFloat() / countdown.totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = SolarAmber)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tool_timer), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Text(
                text = formatCountdownMs(countdown.remainingMs),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                color = if (countdown.isFinished) LiveCoral else SolarAmber,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (countdown.isFinished) LiveCoral else SolarAmber,
                trackColor = ObsidianSurfaceElevated,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 5, 10, 15, 30).forEach { mins ->
                    FilterChip(
                        selected = countdown.totalDurationMs == mins * 60_000L,
                        onClick = { onSetDuration(mins * 60_000L) },
                        label = { Text(stringResource(R.string.minutes_short, mins)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarAmber.copy(alpha = 0.2f),
                            selectedLabelColor = SolarAmber,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onToggle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarAmber,
                        contentColor = IslandPureBlack,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("countdown_toggle_btn"),
                ) {
                    Icon(if (countdown.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(if (countdown.isRunning) R.string.pause else R.string.start), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onReset,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.reset), tint = TextSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SleepTimerCard(
    sleepTimer: SleepTimerState,
    onSetMinutes: (Int) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = ElectricViolet)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(stringResource(R.string.tool_sleep_timer), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(stringResource(R.string.sleep_timer_desc), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
            Text(
                text = formatCountdownMs(sleepTimer.remainingMs),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = if (sleepTimer.isFinished) EmeraldPulse else ElectricViolet,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(15, 30, 45, 60).forEach { mins ->
                    FilterChip(
                        selected = sleepTimer.totalDurationMs == mins * 60_000L,
                        onClick = { onSetMinutes(mins) },
                        label = { Text(stringResource(R.string.minutes_short, mins)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricViolet,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onToggle,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = IslandPureBlack),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(if (sleepTimer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(if (sleepTimer.isRunning) R.string.pause else R.string.start), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onReset,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.reset), tint = TextSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemindersCard(
    reminders: List<QuickReminder>,
    onAdd: (String, Int) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var delayMins by rememberSaveable { mutableIntStateOf(5) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Alarm, contentDescription = null, tint = EmeraldPulse)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tool_reminders), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(stringResource(R.string.reminder_title_hint), color = TextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPulse,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("reminder_title_input"),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 5, 15, 30, 60).forEach { mins ->
                    FilterChip(
                        selected = delayMins == mins,
                        onClick = { delayMins = mins },
                        label = { Text(stringResource(R.string.reminder_in_minutes, mins)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPulse.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldPulse,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title, delayMins)
                        title = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = IslandPureBlack),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_reminder_btn"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_reminder), fontWeight = FontWeight.Bold)
            }

            if (reminders.isEmpty()) {
                Text(stringResource(R.string.no_reminders), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            } else {
                reminders.take(5).forEach { item ->
                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.triggerAtMillis))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = if (item.triggered) TextSecondary else TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text(timeStr, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = EmeraldPulse)
                        }
                        IconButton(onClick = { onRemove(item.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingEventsCard(
    events: List<ScheduleEvent>,
    onAdd: (String, String) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var timeLabel by rememberSaveable { mutableStateOf("") }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Event, contentDescription = null, tint = AuroraCyan)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tool_events), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(stringResource(R.string.event_title_hint), color = TextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("event_title_input"),
            )
            OutlinedTextField(
                value = timeLabel,
                onValueChange = { timeLabel = it },
                placeholder = { Text(stringResource(R.string.event_time_hint), color = TextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("event_time_input"),
            )
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title, timeLabel)
                        title = ""
                        timeLabel = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = IslandPureBlack),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_event_btn"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_event), fontWeight = FontWeight.Bold)
            }

            if (events.isEmpty()) {
                Text(stringResource(R.string.no_events), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            } else {
                events.take(5).forEach { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text(ev.timeLabel, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = AuroraCyan)
                        }
                        IconButton(onClick = { onRemove(ev.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
