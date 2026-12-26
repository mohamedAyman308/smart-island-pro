package com.example.data.repository

import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.FootballMatch
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventType
import com.example.data.model.MatchStatus
import com.example.data.remote.EspnEventDto
import com.example.data.remote.EspnMatchDetailDto
import com.example.data.remote.NetworkClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicInteger

data class FavoriteTeamIndex(
    val ids: Set<String>,
    val exactLowerNames: Set<String>,
    val normalizedNames: Set<String>,
) {
    val isEmpty: Boolean get() = ids.isEmpty() && exactLowerNames.isEmpty() && normalizedNames.isEmpty()
}

class FootballRepository {

    private val majorLeagues = listOf(
        FootballLeagueFilter.UCL,
        FootballLeagueFilter.EUROPA,
        FootballLeagueFilter.EPL,
        FootballLeagueFilter.LALIGA,
        FootballLeagueFilter.SERIE_A,
        FootballLeagueFilter.BUNDESLIGA,
        FootballLeagueFilter.LIGUE_1,
        FootballLeagueFilter.SAUDI_PRO,
        FootballLeagueFilter.EGYPT,
        FootballLeagueFilter.WORLD,
    )

    // Core leagues supplemented on top of ESPN's "all" feed for Live & Today
    private val coreLiveLeagues = listOf(
        FootballLeagueFilter.UCL,
        FootballLeagueFilter.EPL,
        FootballLeagueFilter.LALIGA,
        FootballLeagueFilter.SERIE_A,
        FootballLeagueFilter.BUNDESLIGA,
        FootballLeagueFilter.SAUDI_PRO,
        FootballLeagueFilter.EGYPT,
    )

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheLock = Any()
    private val scoreboardCache = mutableMapOf<String, CachedEntry<List<FootballMatch>>>()
    private val inFlightScoreboards = mutableMapOf<String, InFlightEntry<List<FootballMatch>>>()
    private val teamDirectoryCache = mutableMapOf<String, CachedEntry<List<FavoriteTeam>>>()
    private val inFlightTeamDirectories = mutableMapOf<String, InFlightEntry<List<FavoriteTeam>>>()

    suspend fun fetchMatches(
        filter: FootballLeagueFilter,
        upcomingOnly: Boolean = false,
        forceRefresh: Boolean = false,
    ): Result<List<FootballMatch>> = withContext(Dispatchers.IO) {
        suspendRunCatching {
            val rawList = if (upcomingOnly) {
                val upcomingDates = buildUpcomingDates(days = if (filter == FootballLeagueFilter.ALL) 5 else 6)
                val requests = if (filter == FootballLeagueFilter.ALL) {
                    upcomingDates.map { d -> Triple(FootballLeagueFilter.ALL.slug, null as String?, d as String?) }
                } else {
                    upcomingDates.map { d -> Triple(filter.slug, filter.slug, d as String?) }
                }
                executeScoreboardRequests(requests, forceRefresh = forceRefresh)
            } else {
                val localToday = formatLocalTodayDate()
                val utcToday = formatUtcTodayDate()
                val needsLocalDateQuery = localToday != utcToday
                val requests = if (filter == FootballLeagueFilter.ALL) {
                    buildList {
                        add(Triple(FootballLeagueFilter.ALL.slug, null as String?, null as String?))
                        if (needsLocalDateQuery) {
                            add(Triple(FootballLeagueFilter.ALL.slug, null as String?, localToday))
                        }
                        coreLiveLeagues.forEach { league ->
                            add(Triple(league.slug, league.slug, null as String?))
                        }
                    }
                } else {
                    buildList {
                        add(Triple(filter.slug, filter.slug, null as String?))
                        if (needsLocalDateQuery) {
                            add(Triple(filter.slug, filter.slug, localToday))
                        }
                    }
                }
                executeScoreboardRequests(requests, forceRefresh = forceRefresh)
            }

            val filtered = if (upcomingOnly) {
                val nowCutoff = System.currentTimeMillis() - 15 * 60_000L
                rawList.filter { match ->
                    match.status == MatchStatus.SCHEDULED &&
                        (match.kickoffEpochMs == 0L || match.kickoffEpochMs >= nowCutoff)
                }
            } else {
                rawList
            }
            sortMatches(filtered, upcomingChronological = upcomingOnly)
        }
    }

    suspend fun fetchMatchesForFavoriteTeams(
        favorites: List<FavoriteTeam>,
        upcomingOnly: Boolean = false,
        forceRefresh: Boolean = false,
    ): Result<List<FootballMatch>> = withContext(Dispatchers.IO) {
        suspendRunCatching {
            if (favorites.isEmpty()) return@suspendRunCatching emptyList()
            val index = buildFavoriteIndex(favorites)
            val distinctFavoriteSlugs = favorites
                .asSequence()
                .map { it.leagueSlug }
                .filter { it.isNotBlank() && it != "all" }
                .distinct()
                .take(majorLeagues.size)
                .toList()

            val combined = if (upcomingOnly) {
                val upcomingDates = buildUpcomingDates(days = 5)
                val requests = buildList {
                    upcomingDates.forEach { d ->
                        add(Triple(FootballLeagueFilter.ALL.slug, null as String?, d as String?))
                    }
                    // When a small set of leagues is targeted, include near-term league queries (cached & shared).
                    if (distinctFavoriteSlugs.size <= 4) {
                        distinctFavoriteSlugs.forEach { slug ->
                            upcomingDates.take(3).forEach { d ->
                                add(Triple(slug, slug, d as String?))
                            }
                        }
                    }
                }
                executeScoreboardRequests(requests, forceRefresh = forceRefresh)
            } else {
                val localToday = formatLocalTodayDate()
                val utcToday = formatUtcTodayDate()
                val needsLocalDateQuery = localToday != utcToday
                val requests = buildList {
                    add(Triple(FootballLeagueFilter.ALL.slug, null as String?, null as String?))
                    if (needsLocalDateQuery) {
                        add(Triple(FootballLeagueFilter.ALL.slug, null as String?, localToday))
                    }
                    // Reuse/share only distinct league endpoints (bounded <= 10 regardless of 93+ teams).
                    distinctFavoriteSlugs.forEach { slug ->
                        add(Triple(slug, slug, null as String?))
                    }
                }
                executeScoreboardRequests(requests, forceRefresh = forceRefresh)
            }

            val matched = combined.filter { match -> matchesAnyFavorite(match, index) }
            val statusFiltered = if (upcomingOnly) {
                val nowCutoff = System.currentTimeMillis() - 15 * 60_000L
                matched.filter { match ->
                    match.status == MatchStatus.SCHEDULED &&
                        (match.kickoffEpochMs == 0L || match.kickoffEpochMs >= nowCutoff)
                }
            } else {
                matched
            }
            sortMatches(statusFiltered, upcomingChronological = upcomingOnly)
        }
    }

    suspend fun fetchTeamsDirectory(
        filter: FootballLeagueFilter,
        forceRefresh: Boolean = false,
    ): Result<List<FavoriteTeam>> = withContext(Dispatchers.IO) {
        suspendRunCatching {
            val targets = if (filter == FootballLeagueFilter.ALL) {
                majorLeagues
            } else {
                listOf(filter)
            }
            val results = coroutineScope {
                targets.map { league ->
                    async {
                        suspendRunCatching { fetchSingleTeamDirectoryCached(league, forceRefresh) }
                    }
                }.awaitAll()
            }
            val anySuccess = results.any { it.isSuccess }
            if (!anySuccess) {
                val firstError = results.firstNotNullOfOrNull { it.exceptionOrNull() }
                if (firstError != null) throw firstError
            }
            results
                .mapNotNull { it.getOrNull() }
                .flatten()
                .distinctBy { it.id.ifBlank { it.name.lowercase(Locale.US) } }
                .sortedBy { it.name }
        }
    }

    fun buildFavoriteIndex(favorites: List<FavoriteTeam>): FavoriteTeamIndex {
        if (favorites.isEmpty()) {
            return FavoriteTeamIndex(emptySet(), emptySet(), emptySet())
        }
        val ids = HashSet<String>(favorites.size * 2)
        val exactNames = HashSet<String>(favorites.size * 2)
        val normalizedNames = HashSet<String>(favorites.size * 2)
        for (fav in favorites) {
            if (fav.id.isNotBlank()) ids.add(fav.id)
            if (fav.name.isNotBlank()) {
                exactNames.add(fav.name.lowercase(Locale.US))
                val norm = normalizeTeamName(fav.name)
                if (norm.isNotBlank()) normalizedNames.add(norm)
            }
        }
        return FavoriteTeamIndex(ids = ids, exactLowerNames = exactNames, normalizedNames = normalizedNames)
    }

    fun matchesAnyFavorite(match: FootballMatch, index: FavoriteTeamIndex): Boolean {
        if (index.isEmpty) return false
        if (match.homeTeamId != null && match.homeTeamId in index.ids) return true
        if (match.awayTeamId != null && match.awayTeamId in index.ids) return true
        if (match.homeTeam.lowercase(Locale.US) in index.exactLowerNames) return true
        if (match.awayTeam.lowercase(Locale.US) in index.exactLowerNames) return true
        val normHome = normalizeTeamName(match.homeTeam)
        if (normHome.isNotBlank() && normHome in index.normalizedNames) return true
        val normAway = normalizeTeamName(match.awayTeam)
        return normAway.isNotBlank() && normAway in index.normalizedNames
    }

    fun matchesAnyFavorite(match: FootballMatch, favorites: List<FavoriteTeam>): Boolean {
        if (favorites.isEmpty()) return false
        return matchesAnyFavorite(match, buildFavoriteIndex(favorites))
    }

    suspend fun fetchDetailedMatchEvents(
        leagueSlug: String,
        matchId: String,
        homeTeamId: String? = null,
        homeTeamName: String? = null,
    ): List<MatchEvent> = withContext(Dispatchers.IO) {
        suspendRunCatching {
            val slug = if (leagueSlug == "all") "eng.1" else leagueSlug
            val summary = NetworkClient.footballApi.getMatchSummary(slug, matchId)
            val rosterById = buildMap<String, Pair<String?, String?>> {
                summary.rosters.orEmpty().forEach { rosterTeam ->
                    rosterTeam.roster.orEmpty().forEach { entry ->
                        val athlete = entry.athlete ?: return@forEach
                        val id = athlete.id ?: return@forEach
                        val name = athlete.fullName?.takeIf { it.isNotBlank() }
                            ?: athlete.displayName?.takeIf { it.isNotBlank() }
                            ?: athlete.shortName
                        val img = athlete.headshot?.href?.takeIf { it.isNotBlank() }
                        put(id, name to img)
                    }
                }
            }
            summary.keyEvents.orEmpty().mapIndexedNotNull { idx, ev ->
                val typeText = ev.type?.text.orEmpty()
                val minute = ev.clock?.displayValue?.trim().orEmpty()
                val athletes = ev.participants.orEmpty().mapNotNull { it.athlete }
                    .ifEmpty { ev.athletesInvolved.orEmpty() }
                val primaryAthlete = athletes.firstOrNull()
                val secondaryAthlete = athletes.getOrNull(1)

                val primaryId = primaryAthlete?.id
                val rosterEntry = primaryId?.let { rosterById[it] }
                val player = primaryAthlete?.fullName?.takeIf { it.isNotBlank() }
                    ?: rosterEntry?.first
                    ?: primaryAthlete?.displayName?.takeIf { it.isNotBlank() }
                    ?: primaryAthlete?.shortName?.takeIf { it.isNotBlank() }
                    ?: ev.shortText?.takeIf { it.isNotBlank() }
                    ?: ev.text?.takeIf { it.isNotBlank() }
                    ?: return@mapIndexedNotNull null

                val secondaryName = secondaryAthlete?.fullName?.takeIf { it.isNotBlank() }
                    ?: secondaryAthlete?.id?.let { rosterById[it]?.first }
                    ?: secondaryAthlete?.displayName?.takeIf { it.isNotBlank() }
                    ?: secondaryAthlete?.shortName?.takeIf { it.isNotBlank() }

                val playerImage = resolveAthleteHeadshotUrl(
                    explicitHref = primaryAthlete?.headshot?.href ?: rosterEntry?.second,
                    athleteId = primaryId,
                )

                val eventType = when {
                    ev.scoringPlay == true && typeText.contains("Own Goal", ignoreCase = true) -> MatchEventType.OWN_GOAL
                    ev.scoringPlay == true && typeText.contains("Penalty", ignoreCase = true) -> MatchEventType.PENALTY_GOAL
                    ev.scoringPlay == true || (typeText.contains("Goal", ignoreCase = true) && !typeText.contains("No Goal", ignoreCase = true) && !typeText.contains("Disallowed", ignoreCase = true)) ->
                        MatchEventType.GOAL
                    typeText.contains("Red Card", ignoreCase = true) || typeText.contains("Second Yellow", ignoreCase = true) ->
                        MatchEventType.RED_CARD
                    typeText.contains("Yellow Card", ignoreCase = true) -> MatchEventType.YELLOW_CARD
                    typeText.contains("Substitution", ignoreCase = true) ||
                        typeText.equals("Sub", ignoreCase = true) ||
                        ev.text?.contains("Substitution", ignoreCase = true) == true ->
                        MatchEventType.SUBSTITUTION
                    else -> MatchEventType.OTHER
                }

                val isHome = when {
                    homeTeamId != null && ev.team?.id != null -> ev.team.id == homeTeamId
                    homeTeamName != null && !ev.team?.displayName.isNullOrBlank() ->
                        ev.team?.displayName.equals(homeTeamName, ignoreCase = true)
                    else -> false
                }

                MatchEvent(
                    id = ev.id ?: "${matchId}_$idx",
                    minute = minute,
                    type = eventType,
                    playerName = player,
                    teamName = ev.team?.displayName.orEmpty(),
                    isHome = isHome,
                    playerImageUrl = playerImage,
                    secondaryPlayerName = secondaryName,
                )
            }
        }.getOrElse { emptyList() }
    }

    private suspend fun executeScoreboardRequests(
        requests: List<Triple<String, String?, String?>>,
        forceRefresh: Boolean,
    ): List<FootballMatch> {
        val uniqueRequests = requests.distinctBy { "${it.first}|${it.third.orEmpty()}" }
        val results = coroutineScope {
            uniqueRequests.map { (slug, fallbackSlug, dateParam) ->
                async {
                    suspendRunCatching {
                        fetchSingleLeagueCached(slug, fallbackSlug, dateParam, forceRefresh)
                    }
                }
            }.awaitAll()
        }
        val anySuccess = results.any { it.isSuccess }
        if (!anySuccess) {
            val firstError = results.firstNotNullOfOrNull { it.exceptionOrNull() }
            if (firstError != null) throw firstError
        }
        return results
            .mapNotNull { it.getOrNull() }
            .flatten()
            .distinctBy { it.id }
    }

    private suspend fun fetchSingleLeagueCached(
        slug: String,
        fallbackLeagueSlug: String?,
        dates: String?,
        forceRefresh: Boolean,
    ): List<FootballMatch> {
        val key = "$slug|${dates.orEmpty()}"
        val entry = synchronized(cacheLock) {
            if (!forceRefresh) {
                val cached = scoreboardCache[key]
                if (cached != null && System.currentTimeMillis() - cached.fetchedAtMs < SCOREBOARD_CACHE_TTL_MS) {
                    return@synchronized CachedOrInFlight.Cached(cached.value)
                }
                val existing = inFlightScoreboards[key]
                if (existing != null && !existing.deferred.isCancelled && !existing.deferred.isCompleted) {
                    existing.refCount.incrementAndGet()
                    return@synchronized CachedOrInFlight.InFlight(existing)
                }
            } else {
                inFlightScoreboards.remove(key)
            }

            lateinit var holder: InFlightEntry<List<FootballMatch>>
            val deferred = ioScope.async {
                try {
                    val fetched = fetchSingleLeague(slug, fallbackLeagueSlug, dates)
                    synchronized(cacheLock) {
                        scoreboardCache[key] = CachedEntry(fetched, System.currentTimeMillis())
                    }
                    fetched
                } finally {
                    synchronized(cacheLock) {
                        inFlightScoreboards.remove(key, holder)
                    }
                }
            }
            holder = InFlightEntry(deferred, AtomicInteger(1))
            inFlightScoreboards[key] = holder
            CachedOrInFlight.InFlight(holder)
        }

        return when (entry) {
            is CachedOrInFlight.Cached -> entry.value
            is CachedOrInFlight.InFlight -> awaitRefCounted(key, entry.entry, inFlightScoreboards)
        }
    }

    private suspend fun fetchSingleTeamDirectoryCached(
        league: FootballLeagueFilter,
        forceRefresh: Boolean,
    ): List<FavoriteTeam> {
        val key = league.slug
        val entry = synchronized(cacheLock) {
            if (!forceRefresh) {
                val cached = teamDirectoryCache[key]
                if (cached != null && System.currentTimeMillis() - cached.fetchedAtMs < TEAM_DIRECTORY_CACHE_TTL_MS) {
                    return@synchronized CachedOrInFlight.Cached(cached.value)
                }
                val existing = inFlightTeamDirectories[key]
                if (existing != null && !existing.deferred.isCancelled && !existing.deferred.isCompleted) {
                    existing.refCount.incrementAndGet()
                    return@synchronized CachedOrInFlight.InFlight(existing)
                }
            } else {
                inFlightTeamDirectories.remove(key)
            }

            lateinit var holder: InFlightEntry<List<FavoriteTeam>>
            val deferred = ioScope.async {
                try {
                    val resp = NetworkClient.footballApi.getTeams(league.slug)
                    val leagueBlock = resp.sports?.firstOrNull()?.leagues?.firstOrNull()
                    val leagueDisplay = leagueBlock?.name ?: league.slug.uppercase(Locale.US)
                    val teams = leagueBlock?.teams.orEmpty().mapNotNull { wrapper ->
                        val t = wrapper.team ?: return@mapNotNull null
                        val id = t.id ?: return@mapNotNull null
                        val name = t.displayName ?: t.shortDisplayName ?: return@mapNotNull null
                        val logo = t.logo ?: t.logos?.firstOrNull()?.href
                        FavoriteTeam(
                            id = id,
                            name = name,
                            shortName = t.abbreviation ?: t.shortDisplayName ?: name.take(3).uppercase(Locale.US),
                            logoUrl = logo,
                            leagueSlug = league.slug,
                            leagueName = leagueDisplay,
                        )
                    }
                    synchronized(cacheLock) {
                        teamDirectoryCache[key] = CachedEntry(teams, System.currentTimeMillis())
                    }
                    teams
                } finally {
                    synchronized(cacheLock) {
                        inFlightTeamDirectories.remove(key, holder)
                    }
                }
            }
            holder = InFlightEntry(deferred, AtomicInteger(1))
            inFlightTeamDirectories[key] = holder
            CachedOrInFlight.InFlight(holder)
        }

        return when (entry) {
            is CachedOrInFlight.Cached -> entry.value
            is CachedOrInFlight.InFlight -> awaitRefCounted(key, entry.entry, inFlightTeamDirectories)
        }
    }

    private suspend fun <T> awaitRefCounted(
        key: String,
        entry: InFlightEntry<T>,
        map: MutableMap<String, InFlightEntry<T>>,
    ): T {
        var finishedNormally = false
        return try {
            val result = entry.deferred.await()
            finishedNormally = true
            result
        } finally {
            synchronized(cacheLock) {
                val remaining = entry.refCount.decrementAndGet()
                if (!finishedNormally && remaining <= 0) {
                    map.remove(key, entry)
                    entry.deferred.cancel()
                }
            }
        }
    }

    private suspend fun fetchSingleLeague(
        slug: String,
        fallbackLeagueSlug: String?,
        dates: String?,
    ): List<FootballMatch> {
        val response = NetworkClient.footballApi.getScoreboard(slug, dates)
        val responseLeagueName = response.leagues?.firstOrNull()?.name?.takeIf { it.isNotBlank() }
        val responseLeagueSlug = response.leagues?.firstOrNull()?.slug?.takeIf { it.isNotBlank() }
        val events = response.events.orEmpty()
        return events.mapNotNull { event ->
            val resolvedLeagueName = responseLeagueName
                ?: formatSeasonSlugAsLeague(event.season?.slug)
                ?: slug.uppercase(Locale.US)
            val resolvedSlug = fallbackLeagueSlug ?: responseLeagueSlug ?: slug
            mapEventToMatch(
                event = event,
                defaultLeagueName = resolvedLeagueName,
                leagueSlug = resolvedSlug,
            )
        }
    }

    private fun mapEventToMatch(
        event: EspnEventDto,
        defaultLeagueName: String,
        leagueSlug: String,
    ): FootballMatch? {
        val competition = event.competitions?.firstOrNull() ?: return null
        val competitors = competition.competitors.orEmpty()
        val home = competitors.firstOrNull { it.homeAway.equals("home", ignoreCase = true) }
            ?: competitors.getOrNull(0)
            ?: return null
        val away = competitors.firstOrNull { it.homeAway.equals("away", ignoreCase = true) }
            ?: competitors.getOrNull(1)
            ?: return null

        val homeId = home.team?.id ?: home.id
        val awayId = away.team?.id ?: away.id

        val statusDto = competition.status ?: event.status
        val typeDto = statusDto?.type
        val state = typeDto?.state?.lowercase(Locale.US)
        val typeName = typeDto?.name?.uppercase(Locale.US).orEmpty()

        val status = when {
            state == "in" && (typeName.contains("HALFTIME") || statusDto?.displayClock.equals("HT", true)) ->
                MatchStatus.HALFTIME
            state == "in" -> MatchStatus.LIVE
            state == "post" || typeDto?.completed == true -> MatchStatus.FINISHED
            else -> MatchStatus.SCHEDULED
        }

        val kickoffEpochMs = parseKickoffEpochMs(event.date)
        val kickoffDisplay = formatKickoffTime(event.date, kickoffEpochMs)
        val clock = when (status) {
            MatchStatus.LIVE -> statusDto?.displayClock?.takeIf { it.isNotBlank() }
                ?: typeDto?.shortDetail
                ?: "LIVE"
            MatchStatus.HALFTIME -> "HT"
            MatchStatus.FINISHED -> typeDto?.shortDetail?.takeIf { it.isNotBlank() } ?: "FT"
            MatchStatus.SCHEDULED -> kickoffDisplay
        }

        val events = mapDetailsToEvents(
            details = competition.details.orEmpty(),
            homeTeamId = homeId,
            homeTeamName = home.team?.shortDisplayName ?: home.team?.displayName ?: "Home",
            awayTeamName = away.team?.shortDisplayName ?: away.team?.displayName ?: "Away",
        )

        return FootballMatch(
            id = event.id,
            leagueName = defaultLeagueName,
            leagueSlug = leagueSlug,
            homeTeamId = homeId,
            awayTeamId = awayId,
            homeTeam = home.team?.displayName ?: "Home",
            homeShortName = home.team?.abbreviation ?: home.team?.shortDisplayName ?: "HOM",
            awayTeam = away.team?.displayName ?: "Away",
            awayShortName = away.team?.abbreviation ?: away.team?.shortDisplayName ?: "AWY",
            homeLogoUrl = home.team?.logo ?: home.team?.logos?.firstOrNull()?.href,
            awayLogoUrl = away.team?.logo ?: away.team?.logos?.firstOrNull()?.href,
            homeScore = home.score?.toIntOrNull() ?: 0,
            awayScore = away.score?.toIntOrNull() ?: 0,
            matchClock = clock,
            status = status,
            kickoffDisplay = kickoffDisplay,
            kickoffEpochMs = kickoffEpochMs,
            events = events,
        )
    }

    private fun mapDetailsToEvents(
        details: List<EspnMatchDetailDto>,
        homeTeamId: String?,
        homeTeamName: String,
        awayTeamName: String,
    ): List<MatchEvent> {
        return details.mapIndexedNotNull { index, detail ->
            val primaryAthlete = detail.athletesInvolved?.firstOrNull()
            val secondaryAthlete = detail.athletesInvolved?.getOrNull(1)
            val typeText = detail.type?.text.orEmpty()
            val player = primaryAthlete?.fullName?.takeIf { it.isNotBlank() }
                ?: primaryAthlete?.displayName?.takeIf { it.isNotBlank() }
                ?: primaryAthlete?.shortName?.takeIf { it.isNotBlank() }
                ?: detail.type?.text?.takeIf { it.isNotBlank() }
                ?: return@mapIndexedNotNull null
            val secondaryName = secondaryAthlete?.fullName?.takeIf { it.isNotBlank() }
                ?: secondaryAthlete?.displayName?.takeIf { it.isNotBlank() }
                ?: secondaryAthlete?.shortName?.takeIf { it.isNotBlank() }
            val isHome = detail.team?.id != null && detail.team.id == homeTeamId
            val eventType = when {
                detail.ownGoal == true -> MatchEventType.OWN_GOAL
                detail.penaltyKick == true && detail.scoringPlay == true -> MatchEventType.PENALTY_GOAL
                detail.scoringPlay == true -> MatchEventType.GOAL
                detail.redCard == true -> MatchEventType.RED_CARD
                detail.yellowCard == true -> MatchEventType.YELLOW_CARD
                typeText.contains("Substitution", ignoreCase = true) || typeText.equals("Sub", ignoreCase = true) ->
                    MatchEventType.SUBSTITUTION
                else -> MatchEventType.OTHER
            }
            val playerImage = resolveAthleteHeadshotUrl(
                explicitHref = primaryAthlete?.headshot?.href,
                athleteId = primaryAthlete?.id,
            )
            MatchEvent(
                id = "det_${index}_$player",
                minute = detail.clock?.displayValue?.trim().orEmpty(),
                type = eventType,
                playerName = player,
                teamName = if (isHome) homeTeamName else awayTeamName,
                isHome = isHome,
                playerImageUrl = playerImage,
                secondaryPlayerName = secondaryName,
            )
        }
    }

    private fun resolveAthleteHeadshotUrl(explicitHref: String?, athleteId: String?): String? {
        if (!explicitHref.isNullOrBlank()) return explicitHref
        val cleanId = athleteId?.trim()
        return if (!cleanId.isNullOrBlank() && cleanId.all(Char::isDigit)) {
            "https://a.espncdn.com/i/headshots/soccer/players/full/$cleanId.png"
        } else {
            null
        }
    }

    private fun buildUpcomingDates(days: Int): List<String> {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val cal = Calendar.getInstance()
        return List(days) {
            val value = fmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            value
        }
    }

    private fun formatLocalTodayDate(): String {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return fmt.format(Calendar.getInstance().time)
    }

    private fun formatUtcTodayDate(): String {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Calendar.getInstance().time)
    }

    private fun sortMatches(
        matches: List<FootballMatch>,
        upcomingChronological: Boolean,
    ): List<FootballMatch> {
        return if (upcomingChronological) {
            matches.sortedWith(
                compareBy<FootballMatch>(
                    { if (it.kickoffEpochMs > 0L) it.kickoffEpochMs else Long.MAX_VALUE },
                    { it.leagueName },
                )
            )
        } else {
            matches.sortedWith(
                compareBy<FootballMatch>(
                    {
                        when (it.status) {
                            MatchStatus.LIVE -> 0
                            MatchStatus.HALFTIME -> 1
                            MatchStatus.SCHEDULED -> 2
                            MatchStatus.FINISHED -> 3
                        }
                    },
                    { if (it.kickoffEpochMs > 0L) it.kickoffEpochMs else Long.MAX_VALUE },
                )
            )
        }
    }

    private fun normalizeTeamName(raw: String): String {
        val cleaned = raw.lowercase(Locale.US)
            .replace(NON_ALNUM_REGEX, " ")
            .split(WHITESPACE_REGEX)
            .filter { token -> token.isNotBlank() && token !in TEAM_STOP_WORDS }
        return cleaned.joinToString(" ")
    }

    private fun formatSeasonSlugAsLeague(seasonSlug: String?): String? {
        if (seasonSlug.isNullOrBlank()) return null
        val withoutYears = seasonSlug
            .replace(YEAR_PREFIX_REGEX, "")
            .trim()
        if (withoutYears.isBlank()) return null
        return withoutYears.split("-")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                when (word.lowercase(Locale.US)) {
                    "uefa", "fifa", "caf", "afc", "mls", "efl", "fa", "usa" -> word.uppercase(Locale.US)
                    "laliga" -> "LALIGA"
                    else -> word.replaceFirstChar { ch -> ch.titlecase(Locale.US) }
                }
            }
    }

    private fun parseKickoffEpochMs(isoDate: String?): Long {
        if (isoDate.isNullOrBlank()) return 0L
        for (pattern in ISO_PATTERNS) {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = kotlin.runCatching { parser.parse(isoDate) }.getOrNull()
            if (parsed != null) return parsed.time
        }
        return 0L
    }

    private fun formatKickoffTime(isoDate: String?, epochMs: Long): String {
        if (epochMs > 0L) {
            val out = SimpleDateFormat("MMM d • HH:mm", Locale.getDefault())
            return out.format(epochMs)
        }
        if (isoDate.isNullOrBlank()) return "--:--"
        return isoDate.substringAfter("T", isoDate).take(5)
    }

    private suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private data class CachedEntry<T>(
        val value: T,
        val fetchedAtMs: Long,
    )

    private class InFlightEntry<T>(
        val deferred: Deferred<T>,
        val refCount: AtomicInteger,
    )

    private sealed interface CachedOrInFlight<out T> {
        data class Cached<T>(val value: T) : CachedOrInFlight<T>
        data class InFlight<T>(val entry: InFlightEntry<T>) : CachedOrInFlight<T>
    }

    companion object {
        private const val SCOREBOARD_CACHE_TTL_MS = 15_000L
        private const val TEAM_DIRECTORY_CACHE_TTL_MS = 60_000L

        private val NON_ALNUM_REGEX = Regex("[^a-z0-9\\s]")
        private val WHITESPACE_REGEX = Regex("\\s+")
        private val YEAR_PREFIX_REGEX = Regex("^\\d{4}(-\\d{2,4})?-")
        private val TEAM_STOP_WORDS = setOf("fc", "cf", "afc", "sc", "ac", "as", "ss")
        private val ISO_PATTERNS = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mmXXX",
        )
    }
}
