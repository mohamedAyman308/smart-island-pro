package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import android.os.Looper
import com.example.data.model.AppSettings
import com.example.data.model.BatteryState
import com.example.data.model.ChargingEmojiStyle
import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.FootballMatch
import com.example.data.model.IslandCapsuleMode
import com.example.data.model.IslandShapeStyle
import com.example.data.model.MatchStatus
import com.example.data.model.UiResourceState
import com.example.data.repository.IslandHudSnapshot
import com.example.data.repository.IslandStateCoordinator
import com.example.data.repository.computeShouldShowOverlay
import com.example.ui.components.DynamicIslandPill
import com.example.ui.components.computeChargingEmojiOffsetFraction
import com.example.ui.components.resolveChargingEmoji
import com.example.ui.screens.FootballScreen
import com.example.ui.theme.SmartIslandTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun pumpMainUntil(timeoutMs: Long = 2_500L, predicate: () -> Boolean) {
        val start = System.currentTimeMillis()
        while (!predicate() && System.currentTimeMillis() - start < timeoutMs) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(15L)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Smart Island Pro", appName)
    }

    @Test
    fun `open and close Football repeatedly with 93 favorites renders immediately and cancels cleanly`() {
        val favorites93 = (1..93).map { i ->
            FavoriteTeam(
                id = "team_$i",
                name = "Club $i",
                shortName = "C$i",
                logoUrl = null,
                leagueSlug = "eng.1",
                leagueName = "Premier League",
            )
        }
        val manyMatches = (1..50).map { i ->
            FootballMatch(
                id = "m_$i",
                leagueName = "Premier League",
                leagueSlug = "eng.1",
                homeTeamId = "team_$i",
                awayTeamId = "team_${i + 100}",
                homeTeam = "Club $i",
                homeShortName = "C$i",
                awayTeam = "Visitor $i",
                awayShortName = "V$i",
                homeLogoUrl = null,
                awayLogoUrl = null,
                homeScore = i % 4,
                awayScore = (i + 1) % 3,
                matchClock = "${10 + i}'",
                status = MatchStatus.LIVE,
                kickoffDisplay = "Today",
                kickoffEpochMs = 1_700_000_000_000L + i * 60_000L,
            )
        }

        var showFootball by mutableStateOf(true)
        var enterCount by mutableIntStateOf(0)
        var leaveCount by mutableIntStateOf(0)
        var footballState by mutableStateOf<UiResourceState<List<FootballMatch>>>(UiResourceState.Loading)

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                if (showFootball) {
                    FootballScreen(
                        footballState = footballState,
                        upcomingState = UiResourceState.Success(manyMatches),
                        favoriteTeams = favorites93,
                        favoriteMatchesState = UiResourceState.Success(manyMatches),
                        favoriteUpcomingState = UiResourceState.Success(emptyList()),
                        teamDirectoryState = UiResourceState.Success(favorites93.take(20)),
                        selectedLeague = FootballLeagueFilter.ALL,
                        pinnedMatchId = null,
                        goalAlertBanner = null,
                        inspectedMatch = null,
                        inspectedEvents = emptyList(),
                        isLoadingEvents = false,
                        isWideLayout = true,
                        onEnterFootball = { _, _ -> enterCount++ },
                        onLeaveFootball = { leaveCount++ },
                        onSelectionChanged = { _, _ -> },
                        onSelectLeague = { _, _ -> },
                        onRefresh = { _, _ -> },
                        onPinMatch = {},
                        onInspectMatch = {},
                        onCloseMatchEvents = {},
                        onLoadTeamsDirectory = {},
                        onToggleFavoriteTeam = {},
                        onRemoveFavoriteTeam = {},
                    )
                }
            }
        }

        // Renders UI shell immediately even while data is still Loading
        composeRule.onNodeWithTag("football_tab_live").assertIsDisplayed()
        composeRule.onNodeWithTag("football_tab_favorites").assertIsDisplayed()
        assertEquals(1, enterCount)
        assertEquals(0, leaveCount)

        // Update asynchronously with 50 real matches & verify pagination caps initially
        footballState = UiResourceState.Success(manyMatches)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Favorites (93)").assertIsDisplayed()

        // Switch to Favorites (93) and ensure initial chips are capped with "Show all (93)" toggle
        composeRule.onNodeWithTag("football_tab_favorites").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Show all (93)").assertIsDisplayed()

        // Open and close Football repeatedly (10 cycles) and verify clean enter/leave cancellation balance
        repeat(10) {
            showFootball = false
            composeRule.waitForIdle()
            showFootball = true
            composeRule.waitForIdle()
        }
        assertEquals(11, enterCount)
        assertEquals(10, leaveCount)

        showFootball = false
        composeRule.waitForIdle()
        assertEquals(11, leaveCount)
        assertTrue(enterCount == leaveCount)
    }

    @Test
    fun `football match focus stays locked when goals occur elsewhere or league filter changes`() {
        val coordinator = ApplicationProvider.getApplicationContext<SmartIslandApp>().coordinator
        val m1 = FootballMatch(
            id = "focus_m1",
            leagueName = "Premier League",
            leagueSlug = "eng.1",
            homeTeamId = "t1",
            awayTeamId = "t2",
            homeTeam = "Arsenal",
            homeShortName = "ARS",
            awayTeam = "Chelsea",
            awayShortName = "CHE",
            homeLogoUrl = null,
            awayLogoUrl = null,
            homeScore = 0,
            awayScore = 0,
            matchClock = "25'",
            status = MatchStatus.LIVE,
            kickoffDisplay = "Today",
            kickoffEpochMs = 1_700_000_010_000L,
        )
        val m2 = FootballMatch(
            id = "focus_m2",
            leagueName = "Champions League",
            leagueSlug = "uefa.champions",
            homeTeamId = "t3",
            awayTeamId = "t4",
            homeTeam = "Real Madrid",
            homeShortName = "RMA",
            awayTeam = "Bayern Munich",
            awayShortName = "BAY",
            homeLogoUrl = null,
            awayLogoUrl = null,
            homeScore = 1,
            awayScore = 1,
            matchClock = "60'",
            status = MatchStatus.LIVE,
            kickoffDisplay = "Today",
            kickoffEpochMs = 1_700_000_020_000L,
        )
        val m3 = FootballMatch(
            id = "focus_m3",
            leagueName = "La Liga",
            leagueSlug = "esp.1",
            homeTeamId = "t5",
            awayTeamId = "t6",
            homeTeam = "Barcelona",
            homeShortName = "BAR",
            awayTeam = "Sevilla",
            awayShortName = "SEV",
            homeLogoUrl = null,
            awayLogoUrl = null,
            homeScore = 0,
            awayScore = 0,
            matchClock = "15'",
            status = MatchStatus.LIVE,
            kickoffDisplay = "Today",
            kickoffEpochMs = 1_700_000_030_000L,
        )

        coordinator.processIncomingFootballMatchesForTest(listOf(m1, m2, m3), FootballLeagueFilter.ALL)
        pumpMainUntil { coordinator.hudSnapshot.value.footballMatches.any { it.id == "focus_m2" } }
        assertTrue(coordinator.hudSnapshot.value.footballMatches.any { it.id == "focus_m2" })

        // User picks match 2
        val targetIdx = coordinator.hudSnapshot.value.footballMatches.indexOfFirst { it.id == "focus_m2" }
        coordinator.selectFootballMatchAt(targetIdx)
        pumpMainUntil { coordinator.hudSnapshot.value.pinnedOrLiveMatch?.id == "focus_m2" }
        assertEquals("focus_m2", coordinator.hudSnapshot.value.pinnedOrLiveMatch?.id)

        // Goal scored in m1 MUST NOT steal focus or goal banner away from m2
        coordinator.processIncomingFootballMatchesForTest(
            listOf(m1.copy(homeScore = 1), m2, m3),
            FootballLeagueFilter.ALL,
        )
        pumpMainUntil(timeoutMs = 150L) { false }
        assertEquals("focus_m2", coordinator.hudSnapshot.value.pinnedOrLiveMatch?.id)
        assertNull(coordinator.goalAlertBannerFlow.value)

        // Filtering FootballScreen to La Liga MUST NOT drop focus_m2 from the island
        coordinator.processIncomingFootballMatchesForTest(listOf(m3), FootballLeagueFilter.LALIGA)
        pumpMainUntil(timeoutMs = 150L) { false }
        assertEquals("focus_m2", coordinator.hudSnapshot.value.pinnedOrLiveMatch?.id)

        // Goal scored in the focused match m2 DOES show its goal banner while keeping m2 focused
        coordinator.processIncomingFootballMatchesForTest(
            listOf(m1.copy(homeScore = 1), m2.copy(homeScore = 2), m3),
            FootballLeagueFilter.ALL,
        )
        pumpMainUntil { coordinator.goalAlertBannerFlow.value?.matchId == "focus_m2" }
        assertEquals("focus_m2", coordinator.hudSnapshot.value.pinnedOrLiveMatch?.id)
        assertEquals("focus_m2", coordinator.goalAlertBannerFlow.value?.matchId)
    }

    @Test
    fun `expanded dynamic island football pager stays on selected match after button tap and list reorder`() {
        val m1 = FootballMatch(
            id = "p_m1",
            leagueName = "Premier League",
            leagueSlug = "eng.1",
            homeTeamId = "t1",
            awayTeamId = "t2",
            homeTeam = "Arsenal",
            homeShortName = "ARS",
            awayTeam = "Chelsea",
            awayShortName = "CHE",
            homeLogoUrl = null,
            awayLogoUrl = null,
            homeScore = 1,
            awayScore = 0,
            matchClock = "31'",
            status = MatchStatus.LIVE,
            kickoffDisplay = "Today",
        )
        val m2 = FootballMatch(
            id = "p_m2",
            leagueName = "Champions League",
            leagueSlug = "uefa.champions",
            homeTeamId = "t3",
            awayTeamId = "t4",
            homeTeam = "Real Madrid",
            homeShortName = "RMA",
            awayTeam = "Bayern Munich",
            awayShortName = "BAY",
            homeLogoUrl = null,
            awayLogoUrl = null,
            homeScore = 2,
            awayScore = 2,
            matchClock = "74'",
            status = MatchStatus.LIVE,
            kickoffDisplay = "Today",
        )
        val m3 = FootballMatch(
            id = "p_m3",
            leagueName = "La Liga",
            leagueSlug = "esp.1",
            homeTeamId = "t5",
            awayTeamId = "t6",
            homeTeam = "Barcelona",
            homeShortName = "BAR",
            awayTeam = "Sevilla",
            awayShortName = "SEV",
            homeLogoUrl = null,
            awayLogoUrl = null,
            homeScore = 0,
            awayScore = 1,
            matchClock = "52'",
            status = MatchStatus.LIVE,
            kickoffDisplay = "Today",
        )

        var matchesState by mutableStateOf(listOf(m1, m2, m3))
        var selectedIndexState by mutableIntStateOf(0)

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                val snap = IslandHudSnapshot(
                    activeMode = IslandCapsuleMode.FOOTBALL,
                    isExpanded = true,
                    footballMatches = matchesState,
                    selectedFootballIndex = selectedIndexState,
                    pinnedOrLiveMatch = matchesState.getOrNull(selectedIndexState),
                )
                DynamicIslandPill(
                    snapshot = snap,
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = {},
                    onPrevFootballMatch = {
                        selectedIndexState = (selectedIndexState - 1 + matchesState.size) % matchesState.size
                    },
                    onNextFootballMatch = {
                        selectedIndexState = (selectedIndexState + 1) % matchesState.size
                    },
                    onSelectFootballMatch = { idx ->
                        selectedIndexState = idx
                    },
                )
            }
        }

        composeRule.onNodeWithText("1/3").assertIsDisplayed()
        composeRule.onNodeWithTag("island_next_match_btn").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()

        // Must stay on index 1 (2/3 Real Madrid vs Bayern Munich) and NOT bounce back to 1/3
        assertEquals(1, selectedIndexState)
        composeRule.onNodeWithText("2/3").assertIsDisplayed()
        composeRule.onNodeWithText("Real Madrid").assertIsDisplayed()

        // Prepend a newly started match so Real Madrid shifts from index 1 to index 2
        val m0 = m1.copy(id = "p_m0", homeTeam = "Inter Milan", awayTeam = "AC Milan")
        matchesState = listOf(m0, m1, m2, m3)
        selectedIndexState = 2
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()

        assertEquals(2, selectedIndexState)
        composeRule.onNodeWithText("3/4").assertIsDisplayed()
        composeRule.onNodeWithText("Real Madrid").assertIsDisplayed()
    }

    @Test
    fun `fasting and gaming modes are removed and liquid glass pill shows dual activity bubble`() {
        val modeNames = IslandCapsuleMode.entries.map { it.name }.toSet()
        assertTrue("FASTING" !in modeNames)
        assertTrue("GAMING" !in modeNames)

        var selectedMode: IslandCapsuleMode? = null
        val snap = IslandHudSnapshot(
            activeMode = IslandCapsuleMode.STOPWATCH,
            isExpanded = false,
            stopwatch = com.example.data.model.StopwatchState(
                isRunning = true,
                elapsedMs = 36_000L,
            ),
            media = com.example.data.model.MediaPlaybackState(
                isActive = true,
                isPlaying = true,
                title = "Focus Track",
            ),
        )

        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                DynamicIslandPill(
                    snapshot = snap,
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = { selectedMode = it },
                )
            }
        }

        composeRule.onNodeWithText("00:36").assertIsDisplayed()
        composeRule.onNodeWithTag("liquid_glass_secondary_bubble")
            .assertIsDisplayed()
            .performClick()
        assertEquals(IslandCapsuleMode.MUSIC, selectedMode)
    }

    @Test
    fun `overlay stays always visible like iPhone even when idle`() {
        fun check(
            isExpanded: Boolean = false,
            hasLiveCall: Boolean = false,
            isStopwatchRunning: Boolean = false,
            isCountdownRunning: Boolean = false,
            isMusicPlaying: Boolean = false,
            hasLiveFavoriteMatch: Boolean = false,
            hasActiveNotificationBanner: Boolean = false,
            hasMissedCallBanner: Boolean = false,
            hasActiveReminder: Boolean = false,
            hasFavoriteGoalBanner: Boolean = false,
        ) = computeShouldShowOverlay(
            isExpanded = isExpanded,
            hasLiveCall = hasLiveCall,
            isStopwatchRunning = isStopwatchRunning,
            isCountdownRunning = isCountdownRunning,
            isMusicPlaying = isMusicPlaying,
            hasLiveFavoriteMatch = hasLiveFavoriteMatch,
            hasActiveNotificationBanner = hasActiveNotificationBanner,
            hasMissedCallBanner = hasMissedCallBanner,
            hasActiveReminder = hasActiveReminder,
            hasFavoriteGoalBanner = hasFavoriteGoalBanner,
        )

        // Always visible — idle, active activities, alerts, and expanded
        assertTrue(check())
        assertTrue(check(hasLiveCall = true))
        assertTrue(check(isStopwatchRunning = true))
        assertTrue(check(isCountdownRunning = true))
        assertTrue(check(isMusicPlaying = true))
        assertTrue(check(hasLiveFavoriteMatch = true))
        assertTrue(check(hasActiveNotificationBanner = true))
        assertTrue(check(hasMissedCallBanner = true))
        assertTrue(check(hasActiveReminder = true))
        assertTrue(check(hasFavoriteGoalBanner = true))
        assertTrue(check(isExpanded = true))

        // Snapshot defaults to visible and centered top offset
        assertTrue(IslandHudSnapshot().shouldShowOverlay)
        assertEquals(60_000L, IslandStateCoordinator.NOTIFICATION_BANNER_TIMEOUT_MS)
        assertEquals(4, AppSettings().islandTopOffsetDp)
    }

    @Test
    fun `island shapes and charging companion emoji travel from 1 percent to 100 percent`() {
        val defaults = AppSettings()
        assertEquals(IslandShapeStyle.WATER_DROP, defaults.islandShapeStyle)
        assertEquals(ChargingEmojiStyle.AUTO, defaults.chargingEmojiStyle)

        // Emoji progresses smoothly from near-start (1%) to end (100%)
        assertEquals(0.01f, computeChargingEmojiOffsetFraction(1), 0.001f)
        assertEquals(0.50f, computeChargingEmojiOffsetFraction(50), 0.001f)
        assertEquals(1.00f, computeChargingEmojiOffsetFraction(100), 0.001f)
        assertEquals(0f, computeChargingEmojiOffsetFraction(-5), 0.001f)
        assertEquals(1f, computeChargingEmojiOffsetFraction(120), 0.001f)

        // Auto emoji mood mapping & OFF preset
        assertEquals("🔋", resolveChargingEmoji(ChargingEmojiStyle.AUTO, 5, true))
        assertEquals("🪫", resolveChargingEmoji(ChargingEmojiStyle.AUTO, 5, false))
        assertEquals("🚶", resolveChargingEmoji(ChargingEmojiStyle.AUTO, 35, true))
        assertEquals("⚡", resolveChargingEmoji(ChargingEmojiStyle.AUTO, 65, true))
        assertEquals("🔥", resolveChargingEmoji(ChargingEmojiStyle.AUTO, 90, true))
        assertEquals("🎉", resolveChargingEmoji(ChargingEmojiStyle.AUTO, 100, true))
        assertEquals("🚀", resolveChargingEmoji(ChargingEmojiStyle.ROCKET, 42, true))
        assertNull(resolveChargingEmoji(ChargingEmojiStyle.OFF, 42, true))

        // Render expanded charging battery pill with AURORA_RING shape and ROCKET emoji
        val snap = IslandHudSnapshot(
            activeMode = IslandCapsuleMode.BATTERY,
            isExpanded = true,
            settings = AppSettings(
                islandShapeStyle = IslandShapeStyle.AURORA_RING,
                chargingEmojiStyle = ChargingEmojiStyle.ROCKET,
            ),
            battery = BatteryState(
                percentage = 32,
                isCharging = true,
            ),
        )
        composeRule.setContent {
            SmartIslandTheme(languageCode = "en") {
                DynamicIslandPill(
                    snapshot = snap,
                    onTapPill = {},
                    onLongPressPill = {},
                    onPlayPause = {},
                    onNextTrack = {},
                    onPrevTrack = {},
                    onSeekTo = {},
                    onOpenNotification = {},
                    onDismissNotification = {},
                    onSelectMode = {},
                )
            }
        }
        composeRule.onNodeWithTag("charging_emoji_track", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("charging_traveling_emoji", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("🚀", useUnmergedTree = true).assertIsDisplayed()
    }
}
