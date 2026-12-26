package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface EspnFootballApiService {
    @GET("apis/site/v2/sports/soccer/{league}/scoreboard")
    suspend fun getScoreboard(
        @Path("league") leagueSlug: String,
        @Query("dates") dates: String? = null,
    ): EspnScoreboardResponse

    @GET("apis/site/v2/sports/soccer/{league}/summary")
    suspend fun getMatchSummary(
        @Path("league") leagueSlug: String,
        @Query("event") eventId: String,
    ): EspnMatchSummaryResponse

    @GET("apis/site/v2/sports/soccer/{league}/teams")
    suspend fun getTeams(
        @Path("league") leagueSlug: String,
    ): EspnTeamsResponse
}

@JsonClass(generateAdapter = true)
data class EspnScoreboardResponse(
    val leagues: List<EspnLeagueDto>?,
    val events: List<EspnEventDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnLeagueDto(
    val id: String?,
    val name: String?,
    val abbreviation: String?,
    val slug: String?,
)

@JsonClass(generateAdapter = true)
data class EspnEventDto(
    val id: String,
    val date: String?,
    val name: String?,
    val shortName: String?,
    val season: EspnSeasonDto? = null,
    val competitions: List<EspnCompetitionDto>?,
    val status: EspnStatusDto?,
)

@JsonClass(generateAdapter = true)
data class EspnSeasonDto(
    val year: Int? = null,
    val type: Int? = null,
    val slug: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnCompetitionDto(
    val id: String?,
    val competitors: List<EspnCompetitorDto>?,
    val status: EspnStatusDto?,
    val details: List<EspnMatchDetailDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnMatchDetailDto(
    val type: EspnDetailTypeDto?,
    val clock: EspnClockDto?,
    val team: EspnDetailTeamRefDto?,
    val scoringPlay: Boolean?,
    val yellowCard: Boolean?,
    val redCard: Boolean?,
    val penaltyKick: Boolean?,
    val ownGoal: Boolean?,
    val athletesInvolved: List<EspnAthleteDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnDetailTypeDto(
    val id: String?,
    val text: String?,
)

@JsonClass(generateAdapter = true)
data class EspnClockDto(
    val displayValue: String?,
)

@JsonClass(generateAdapter = true)
data class EspnDetailTeamRefDto(
    val id: String?,
)

@JsonClass(generateAdapter = true)
data class EspnHeadshotDto(
    val href: String?,
)

@JsonClass(generateAdapter = true)
data class EspnAthleteDto(
    val id: String?,
    val fullName: String?,
    val displayName: String?,
    val shortName: String?,
    val headshot: EspnHeadshotDto? = null,
)

@JsonClass(generateAdapter = true)
data class EspnCompetitorDto(
    val id: String?,
    val homeAway: String?,
    val score: String?,
    val team: EspnTeamDto?,
)

@JsonClass(generateAdapter = true)
data class EspnTeamDto(
    val id: String?,
    val displayName: String?,
    val shortDisplayName: String?,
    val abbreviation: String?,
    val logo: String?,
    val logos: List<EspnLogoDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnLogoDto(
    val href: String?,
)

@JsonClass(generateAdapter = true)
data class EspnTeamsResponse(
    val sports: List<EspnSportTeamsDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnSportTeamsDto(
    val leagues: List<EspnLeagueTeamsDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnLeagueTeamsDto(
    val name: String?,
    val slug: String?,
    val teams: List<EspnTeamWrapperDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnTeamWrapperDto(
    val team: EspnTeamDto?,
)

@JsonClass(generateAdapter = true)
data class EspnStatusDto(
    val displayClock: String?,
    val type: EspnStatusTypeDto?,
)

@JsonClass(generateAdapter = true)
data class EspnStatusTypeDto(
    val id: String?,
    val name: String?,
    val state: String?,
    val completed: Boolean?,
    val description: String?,
    val detail: String?,
    val shortDetail: String?,
)

@JsonClass(generateAdapter = true)
data class EspnMatchSummaryResponse(
    val keyEvents: List<EspnKeyEventDto>?,
    val rosters: List<EspnRosterTeamDto>? = null,
)

@JsonClass(generateAdapter = true)
data class EspnRosterTeamDto(
    val homeAway: String?,
    val team: EspnDetailTeamDto?,
    val roster: List<EspnRosterEntryDto>?,
)

@JsonClass(generateAdapter = true)
data class EspnRosterEntryDto(
    val athlete: EspnAthleteDto?,
)

@JsonClass(generateAdapter = true)
data class EspnKeyEventDto(
    val id: String?,
    val text: String?,
    val shortText: String?,
    val clock: EspnClockDto?,
    val type: EspnDetailTypeDto?,
    val team: EspnDetailTeamDto?,
    val scoringPlay: Boolean?,
    val participants: List<EspnParticipantDto>?,
    val athletesInvolved: List<EspnAthleteDto>? = null,
)

@JsonClass(generateAdapter = true)
data class EspnDetailTeamDto(
    val id: String?,
    val displayName: String?,
)

@JsonClass(generateAdapter = true)
data class EspnParticipantDto(
    val athlete: EspnAthleteDto?,
)
