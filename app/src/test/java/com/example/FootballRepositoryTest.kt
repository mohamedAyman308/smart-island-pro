package com.example

import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.MatchStatus
import com.example.data.repository.FootballRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FootballRepositoryTest {

    private val repo = FootballRepository()

    @Test
    fun fetchLiveAndTodayAllLeaguesReturnsRealMatches(): Unit = runBlocking {
        val result = repo.fetchMatches(FootballLeagueFilter.ALL, upcomingOnly = false)
        assertTrue("Expected success but got: ${result.exceptionOrNull()}", result.isSuccess)
        val matches = result.getOrThrow()
        println("Live & Today ALL matches count = ${matches.size}")
        matches.take(5).forEach {
            println("  [${it.leagueName} | ${it.leagueSlug}] ${it.homeTeam} ${it.homeScore}-${it.awayScore} ${it.awayTeam} (${it.status}, ${it.matchClock})")
        }
        assertTrue("Expected real live/today matches from ESPN API", matches.isNotEmpty())
        assertTrue("League name should be resolved instead of raw 'ALL'", matches.none { it.leagueName == "ALL" })
    }

    @Test
    fun fetchUpcomingAllLeaguesReturnsScheduledMatches(): Unit = runBlocking {
        val result = repo.fetchMatches(FootballLeagueFilter.ALL, upcomingOnly = true)
        assertTrue("Expected upcoming success but got: ${result.exceptionOrNull()}", result.isSuccess)
        val upcoming = result.getOrThrow()
        println("Upcoming ALL matches count = ${upcoming.size}")
        upcoming.take(5).forEach {
            println("  [${it.leagueName}] ${it.homeTeam} vs ${it.awayTeam} (${it.kickoffDisplay})")
        }
        assertTrue("Expected real upcoming fixtures from ESPN API", upcoming.isNotEmpty())
        assertTrue("All upcoming fixtures must be SCHEDULED", upcoming.all { it.status == MatchStatus.SCHEDULED })
    }

    @Test
    fun fetchTeamsDirectoryAndFavoriteMatchesWorks(): Unit = runBlocking {
        val dirResult = repo.fetchTeamsDirectory(FootballLeagueFilter.EPL)
        assertTrue("Expected EPL teams success but got: ${dirResult.exceptionOrNull()}", dirResult.isSuccess)
        val teams = dirResult.getOrThrow()
        assertTrue("Expected 20 EPL teams", teams.size >= 18)

        val allLive = repo.fetchMatches(FootballLeagueFilter.ALL, upcomingOnly = false).getOrThrow()
        val allUpcoming = repo.fetchMatches(FootballLeagueFilter.ALL, upcomingOnly = true).getOrThrow()
        val samplePool = (allLive + allUpcoming)
        assertFalse("Expected matches in sample pool", samplePool.isEmpty())

        val pickedMatch = samplePool.first()
        val favTeam = FavoriteTeam(
            id = pickedMatch.homeTeamId ?: "",
            name = pickedMatch.homeTeam,
            shortName = pickedMatch.homeShortName,
            logoUrl = pickedMatch.homeLogoUrl,
            leagueSlug = pickedMatch.leagueSlug,
            leagueName = pickedMatch.leagueName,
        )

        val favLive = repo.fetchMatchesForFavoriteTeams(listOf(favTeam), upcomingOnly = false).getOrThrow()
        val favUpcoming = repo.fetchMatchesForFavoriteTeams(listOf(favTeam), upcomingOnly = true).getOrThrow()
        println("Favorite team '${favTeam.name}' -> live/today=${favLive.size}, upcoming=${favUpcoming.size}")
        assertTrue(
            "Expected at least one live/today or upcoming match for selected team ${favTeam.name}",
            favLive.isNotEmpty() || favUpcoming.isNotEmpty(),
        )
    }

    @Test
    fun fetchMatchesFor93FavoriteTeamsIsFastAndAccurate(): Unit = runBlocking {
        val allMatches = repo.fetchMatches(FootballLeagueFilter.ALL, upcomingOnly = false).getOrThrow()
        assertTrue(allMatches.isNotEmpty())

        // Construct 93 favorite teams across multiple leagues
        val leagueSlugs = listOf("eng.1", "esp.1", "ita.1", "ger.1", "fra.1", "uefa.champions", "ksa.1", "caf.champions")
        val firstMatch = allMatches.first()
        val favs93 = (0 until 93).map { i ->
            if (i == 0) {
                FavoriteTeam(
                    id = firstMatch.homeTeamId ?: "team_0",
                    name = firstMatch.homeTeam,
                    shortName = firstMatch.homeShortName,
                    logoUrl = firstMatch.homeLogoUrl,
                    leagueSlug = firstMatch.leagueSlug,
                    leagueName = firstMatch.leagueName,
                )
            } else {
                FavoriteTeam(
                    id = "synth_team_$i",
                    name = "Synthetic Club $i FC",
                    shortName = "SC$i",
                    logoUrl = null,
                    leagueSlug = leagueSlugs[i % leagueSlugs.size],
                    leagueName = "League ${i % leagueSlugs.size}",
                )
            }
        }

        val startBuildMs = System.currentTimeMillis()
        val index = repo.buildFavoriteIndex(favs93)
        var matchCount = 0
        repeat(20) {
            allMatches.forEach { m ->
                if (repo.matchesAnyFavorite(m, index)) matchCount++
            }
        }
        val indexElapsedMs = System.currentTimeMillis() - startBuildMs
        println("O(1) favorite index across ${allMatches.size} matches x 93 favorites x 20 iterations took ${indexElapsedMs}ms (hits=$matchCount)")
        assertTrue("Expected index matching to finish quickly, took ${indexElapsedMs}ms", indexElapsedMs < 1500L)
        assertTrue("Expected first match team to match in O(1) index", matchCount >= 20)

        val favLive = repo.fetchMatchesForFavoriteTeams(favs93, upcomingOnly = false, forceRefresh = false)
        assertTrue("Expected success with 93 favorite teams: ${favLive.exceptionOrNull()}", favLive.isSuccess)
        assertTrue(favLive.getOrThrow().any { it.id == firstMatch.id })
    }

    @Test
    fun concurrentDuplicateCallsShareSingleFlightAndCancelCleanly(): Unit = runBlocking {
        // Two simultaneous requests for the same league share execution cleanly
        val a = async { repo.fetchMatches(FootballLeagueFilter.EPL, upcomingOnly = false, forceRefresh = true) }
        val b = async { repo.fetchMatches(FootballLeagueFilter.EPL, upcomingOnly = false, forceRefresh = false) }
        val resA = a.await()
        val resB = b.await()
        assertTrue(resA.isSuccess)
        assertTrue(resB.isSuccess)
        assertEquals(resA.getOrThrow().size, resB.getOrThrow().size)

        // Cancel a newly launched request immediately and verify repository stays healthy afterwards
        var caughtCancellation = false
        val job = launch {
            try {
                repo.fetchMatches(FootballLeagueFilter.LALIGA, upcomingOnly = true, forceRefresh = true)
            } catch (e: CancellationException) {
                caughtCancellation = true
                throw e
            }
        }
        delay(5L)
        job.cancel()
        job.join()
        assertTrue("Expected job cancellation state", job.isCancelled || caughtCancellation)

        val followUp = repo.fetchMatches(FootballLeagueFilter.LALIGA, upcomingOnly = true, forceRefresh = false)
        assertTrue("Repository must recover cleanly after cancellation: ${followUp.exceptionOrNull()}", followUp.isSuccess)
    }

    @Test
    fun fetchDetailedEventsHandlesSummarySchema(): Unit = runBlocking {
        val live = repo.fetchMatches(FootballLeagueFilter.EPL, upcomingOnly = false).getOrThrow()
        val withEvents = live.firstOrNull { it.events.isNotEmpty() } ?: live.firstOrNull()
        if (withEvents != null) {
            val detailed = repo.fetchDetailedMatchEvents(
                leagueSlug = withEvents.leagueSlug,
                matchId = withEvents.id,
                homeTeamId = withEvents.homeTeamId,
                homeTeamName = withEvents.homeTeam,
            )
            println("Detailed events for ${withEvents.homeTeam} vs ${withEvents.awayTeam}: ${detailed.size}")
        }
    }
}
