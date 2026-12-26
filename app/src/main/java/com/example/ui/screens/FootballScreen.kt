package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Square
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FavoriteTeam
import com.example.data.model.FootballLeagueFilter
import com.example.data.model.FootballMatch
import com.example.data.model.GoalAlertBanner
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventType
import com.example.data.model.UiResourceState
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TeamCrest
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

private const val MATCH_PAGE_SIZE = 20
private const val TEAM_PICKER_PAGE_SIZE = 25
private const val INITIAL_FAVORITE_CHIPS_CAP = 16

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FootballScreen(
    footballState: UiResourceState<List<FootballMatch>>,
    upcomingState: UiResourceState<List<FootballMatch>>,
    favoriteTeams: List<FavoriteTeam>,
    favoriteMatchesState: UiResourceState<List<FootballMatch>>,
    favoriteUpcomingState: UiResourceState<List<FootballMatch>>,
    teamDirectoryState: UiResourceState<List<FavoriteTeam>>,
    selectedLeague: FootballLeagueFilter,
    pinnedMatchId: String?,
    goalAlertBanner: GoalAlertBanner?,
    inspectedMatch: FootballMatch?,
    inspectedEvents: List<MatchEvent>,
    isLoadingEvents: Boolean,
    isWideLayout: Boolean,
    onEnterFootball: (showUpcoming: Boolean, showFavoritesOnly: Boolean) -> Unit,
    onLeaveFootball: () -> Unit,
    onSelectionChanged: (showUpcoming: Boolean, showFavoritesOnly: Boolean) -> Unit,
    onSelectLeague: (FootballLeagueFilter, showUpcoming: Boolean) -> Unit,
    onRefresh: (showUpcoming: Boolean, showFavoritesOnly: Boolean) -> Unit,
    onPinMatch: (String) -> Unit,
    onInspectMatch: (FootballMatch) -> Unit,
    onCloseMatchEvents: () -> Unit,
    onLoadTeamsDirectory: (FootballLeagueFilter) -> Unit,
    onToggleFavoriteTeam: (FavoriteTeam) -> Unit,
    onRemoveFavoriteTeam: (String) -> Unit,
) {
    // Schedule filter: false = Live & Today, true = Upcoming Fixtures
    var showUpcoming by rememberSaveable { mutableStateOf(false) }
    // Team scope: false = All Teams, true = Favorite Teams Only
    var showFavoritesOnly by rememberSaveable { mutableStateOf(false) }
    var showTeamPickerSheet by rememberSaveable { mutableStateOf(false) }
    var teamSearchQuery by rememberSaveable { mutableStateOf("") }
    // Default picker to EPL (1 league) so opening the picker never loads 90+ teams at once.
    var pickerLeague by remember { mutableStateOf(FootballLeagueFilter.EPL) }
    var hasInitializedSession by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onEnterFootball(showUpcoming, showFavoritesOnly)
        hasInitializedSession = true
        onDispose {
            hasInitializedSession = false
            onLeaveFootball()
        }
    }

    LaunchedEffect(showUpcoming, showFavoritesOnly) {
        if (hasInitializedSession) {
            onSelectionChanged(showUpcoming, showFavoritesOnly)
        }
    }

    LaunchedEffect(showTeamPickerSheet, pickerLeague) {
        if (showTeamPickerSheet) {
            onLoadTeamsDirectory(pickerLeague)
        }
    }

    val activeResource = when {
        showFavoritesOnly && showUpcoming -> favoriteUpcomingState
        showFavoritesOnly -> favoriteMatchesState
        showUpcoming -> upcomingState
        else -> footballState
    }
    val hasDisplayedMatches = (activeResource as? UiResourceState.Success)?.data?.isNotEmpty() == true
    val isBackgroundLoading = activeResource is UiResourceState.Loading

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.football_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(stringResource(R.string.football_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showTeamPickerSheet = true },
                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("manage_favorite_teams_btn"),
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.football_manage_favorites), color = EmeraldPulse)
                }
                IconButton(
                    onClick = { onRefresh(showUpcoming, showFavoritesOnly) },
                    modifier = Modifier.testTag("football_refresh_btn"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.refresh), tint = AuroraCyan)
                }
            }
        }

        // Real-Time Goal Alert Banner (static layout to avoid extra animation overhead)
        goalAlertBanner?.let { goal ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldPulse.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${stringResource(R.string.goal_minute_format, goal.minute)} • ${goal.scoringTeamName}",
                                color = EmeraldPulse,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = goal.scorerName.ifBlank { stringResource(R.string.goal_unlisted_scorer) },
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    Text(
                        text = "${goal.homeShort} ${goal.homeScore}-${goal.awayScore} ${goal.awayShort}",
                        color = TextPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
            }
        }

        if (isBackgroundLoading && hasDisplayedMatches) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianSurfaceElevated,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.football_updating),
                    color = AuroraCyan,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        // Schedule & Team Scope Controls:
        // Live & Today | Upcoming Fixtures  +  All Teams | Favorites (N)
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = !showUpcoming,
                onClick = { showUpcoming = false },
                label = { Text(stringResource(R.string.football_tab_live)) },
                modifier = Modifier.testTag("football_tab_live"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                    selectedLabelColor = AuroraCyan,
                    containerColor = ObsidianSurfaceElevated,
                    labelColor = TextSecondary,
                ),
            )
            FilterChip(
                selected = showUpcoming,
                onClick = { showUpcoming = true },
                label = { Text(stringResource(R.string.football_tab_upcoming)) },
                modifier = Modifier.testTag("football_tab_upcoming"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                    selectedLabelColor = AuroraCyan,
                    containerColor = ObsidianSurfaceElevated,
                    labelColor = TextSecondary,
                ),
            )
            FilterChip(
                selected = !showFavoritesOnly,
                onClick = { showFavoritesOnly = false },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = if (!showFavoritesOnly) EmeraldPulse else TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                },
                label = { Text(stringResource(R.string.football_all_teams)) },
                modifier = Modifier.testTag("football_tab_all_teams"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPulse.copy(alpha = 0.2f),
                    selectedLabelColor = EmeraldPulse,
                    containerColor = ObsidianSurfaceElevated,
                    labelColor = TextSecondary,
                ),
            )
            FilterChip(
                selected = showFavoritesOnly,
                onClick = { showFavoritesOnly = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (showFavoritesOnly) EmeraldPulse else TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                },
                label = { Text("${stringResource(R.string.football_tab_favorites)} (${favoriteTeams.size})") },
                modifier = Modifier.testTag("football_tab_favorites"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPulse.copy(alpha = 0.2f),
                    selectedLabelColor = EmeraldPulse,
                    containerColor = ObsidianSurfaceElevated,
                    labelColor = TextSecondary,
                ),
            )
        }

        Spacer(Modifier.height(8.dp))

        if (showFavoritesOnly) {
            FavoriteTeamsSection(
                favoriteTeams = favoriteTeams,
                showUpcoming = showUpcoming,
                favoriteMatchesState = favoriteMatchesState,
                favoriteUpcomingState = favoriteUpcomingState,
                pinnedMatchId = pinnedMatchId,
                isWideLayout = isWideLayout,
                onOpenTeamPicker = { showTeamPickerSheet = true },
                onSwitchToUpcoming = { showUpcoming = true },
                onSwitchToAllTeams = { showFavoritesOnly = false },
                onRemoveFavoriteTeam = onRemoveFavoriteTeam,
                onRefresh = { onRefresh(showUpcoming, true) },
                onPinMatch = onPinMatch,
                onInspectMatch = onInspectMatch,
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(FootballLeagueFilter.entries, key = { it.slug }) { filter ->
                    val selected = filter == selectedLeague
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLeague(filter, showUpcoming) },
                        label = { Text(stringResource(filter.labelRes)) },
                        modifier = Modifier.testTag("league_chip_${filter.slug}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPulse.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldPulse,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            val allTeamsUpcomingCount = (upcomingState as? UiResourceState.Success)?.data?.size ?: 0
            MatchesResourceGrid(
                resource = activeResource,
                paginationResetKey = "${showUpcoming}_all_${selectedLeague.slug}",
                pinnedMatchId = pinnedMatchId,
                isWideLayout = isWideLayout,
                emptyMessage = stringResource(R.string.football_empty),
                secondaryActionLabel = if (!showUpcoming && allTeamsUpcomingCount > 0) {
                    "${stringResource(R.string.football_view_upcoming)} ($allTeamsUpcomingCount)"
                } else null,
                onSecondaryAction = if (!showUpcoming && allTeamsUpcomingCount > 0) {
                    { showUpcoming = true }
                } else null,
                onRefresh = { onRefresh(showUpcoming, false) },
                onPinMatch = onPinMatch,
                onInspectMatch = onInspectMatch,
            )
        }
    }

    // Favorite Team Picker Modal Bottom Sheet
    if (showTeamPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTeamPickerSheet = false },
            containerColor = ObsidianSurface,
            contentColor = TextPrimary,
        ) {
            val favoriteIdSet = remember(favoriteTeams) { favoriteTeams.mapTo(HashSet()) { it.id } }
            val favoriteNameSet = remember(favoriteTeams) { favoriteTeams.mapTo(HashSet()) { it.name.lowercase() } }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.football_add_favorite_teams), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    IconButton(onClick = { showTeamPickerSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = teamSearchQuery,
                    onValueChange = { teamSearchQuery = it },
                    placeholder = { Text(stringResource(R.string.football_search_team_hint), color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AuroraCyan) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPulse,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FootballLeagueFilter.entries, key = { it.slug }) { filter ->
                        FilterChip(
                            selected = filter == pickerLeague,
                            onClick = { pickerLeague = filter },
                            label = { Text(stringResource(filter.labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPulse.copy(alpha = 0.2f),
                                selectedLabelColor = EmeraldPulse,
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }

                when (teamDirectoryState) {
                    is UiResourceState.Idle, is UiResourceState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator(color = EmeraldPulse)
                                Text(stringResource(R.string.football_loading_teams), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    is UiResourceState.Error -> {
                        Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(stringResource(R.string.football_error), color = TextSecondary)
                                Button(onClick = { onLoadTeamsDirectory(pickerLeague) }) {
                                    Text(stringResource(R.string.retry))
                                }
                            }
                        }
                    }

                    is UiResourceState.Success -> {
                        val filtered = remember(teamDirectoryState.data, teamSearchQuery) {
                            if (teamSearchQuery.isBlank()) teamDirectoryState.data
                            else teamDirectoryState.data.filter {
                                it.name.contains(teamSearchQuery, ignoreCase = true) ||
                                    it.shortName.contains(teamSearchQuery, ignoreCase = true) ||
                                    it.leagueName.contains(teamSearchQuery, ignoreCase = true)
                            }
                        }
                        var pickerLimit by remember(pickerLeague, teamSearchQuery) {
                            mutableIntStateOf(TEAM_PICKER_PAGE_SIZE)
                        }
                        val visibleDirectoryTeams = remember(filtered, pickerLimit) {
                            filtered.take(pickerLimit)
                        }
                        val pickerListState = rememberLazyListState()
                        val shouldLoadMoreTeams by remember(visibleDirectoryTeams.size, filtered.size) {
                            derivedStateOf {
                                val lastVisible = pickerListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                visibleDirectoryTeams.size < filtered.size &&
                                    lastVisible >= visibleDirectoryTeams.size - 5
                            }
                        }
                        LaunchedEffect(shouldLoadMoreTeams) {
                            if (shouldLoadMoreTeams) {
                                pickerLimit = (pickerLimit + TEAM_PICKER_PAGE_SIZE).coerceAtMost(filtered.size)
                            }
                        }

                        LazyColumn(
                            state = pickerListState,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            modifier = Modifier.height(340.dp),
                        ) {
                            items(
                                items = visibleDirectoryTeams,
                                key = { "${it.leagueSlug}_${it.id}" },
                            ) { team ->
                                val isFav = team.id in favoriteIdSet ||
                                    team.name.lowercase() in favoriteNameSet
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ObsidianSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isFav) EmeraldPulse.copy(alpha = 0.65f) else HairlineBorder,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleFavoriteTeam(team) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            TeamCrest(team.logoUrl, team.shortName, 34)
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(team.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(team.leagueName, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Check else Icons.Rounded.Add,
                                            contentDescription = stringResource(if (isFav) R.string.football_added else R.string.football_add_team),
                                            tint = if (isFav) EmeraldPulse else AuroraCyan,
                                        )
                                    }
                                }
                            }
                            if (visibleDirectoryTeams.size < filtered.size) {
                                item(key = "load_more_teams") {
                                    TextButton(
                                        onClick = {
                                            pickerLimit = (pickerLimit + TEAM_PICKER_PAGE_SIZE).coerceAtMost(filtered.size)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "${stringResource(R.string.football_load_more)} (${visibleDirectoryTeams.size}/${filtered.size})",
                                            color = AuroraCyan,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (inspectedMatch != null) {
        ModalBottomSheet(
            onDismissRequest = onCloseMatchEvents,
            containerColor = ObsidianSurface,
            contentColor = TextPrimary,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.match_events_title), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    IconButton(onClick = onCloseMatchEvents) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.dismiss), tint = TextSecondary)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        TeamCrest(inspectedMatch.homeLogoUrl, inspectedMatch.homeShortName, 34)
                        Spacer(Modifier.width(8.dp))
                        Text(inspectedMatch.homeTeam, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        text = "${inspectedMatch.homeScore} : ${inspectedMatch.awayScore}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                        Text(inspectedMatch.awayTeam, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(8.dp))
                        TeamCrest(inspectedMatch.awayLogoUrl, inspectedMatch.awayShortName, 34)
                    }
                }

                if (isLoadingEvents) {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = EmeraldPulse)
                    }
                } else if (inspectedEvents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_match_events), color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        modifier = Modifier.height(260.dp),
                    ) {
                        items(inspectedEvents, key = { it.id }) { event ->
                            MatchEventRow(event)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteTeamsSection(
    favoriteTeams: List<FavoriteTeam>,
    showUpcoming: Boolean,
    favoriteMatchesState: UiResourceState<List<FootballMatch>>,
    favoriteUpcomingState: UiResourceState<List<FootballMatch>>,
    pinnedMatchId: String?,
    isWideLayout: Boolean,
    onOpenTeamPicker: () -> Unit,
    onSwitchToUpcoming: () -> Unit,
    onSwitchToAllTeams: () -> Unit,
    onRemoveFavoriteTeam: (String) -> Unit,
    onRefresh: () -> Unit,
    onPinMatch: (String) -> Unit,
    onInspectMatch: (FootballMatch) -> Unit,
) {
    if (favoriteTeams.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(44.dp))
                    Text(stringResource(R.string.football_favorites_empty_title), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        stringResource(R.string.football_favorites_empty_desc),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onOpenTeamPicker,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = IslandPureBlack),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("empty_add_fav_teams_btn"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.football_add_favorite_teams), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onSwitchToAllTeams,
                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("empty_view_all_teams_btn"),
                        ) {
                            Text(stringResource(R.string.football_view_all_teams), color = AuroraCyan)
                        }
                    }
                }
            }
        }
        return
    }

    var showAllFavoriteChips by rememberSaveable { mutableStateOf(false) }
    val visibleFavoriteChips = remember(favoriteTeams, showAllFavoriteChips) {
        if (showAllFavoriteChips || favoriteTeams.size <= INITIAL_FAVORITE_CHIPS_CAP) {
            favoriteTeams
        } else {
            favoriteTeams.take(INITIAL_FAVORITE_CHIPS_CAP)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Selected Favorite Teams strip capped initially so 93+ favorites never render all logos at once
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (favoriteTeams.size > INITIAL_FAVORITE_CHIPS_CAP) {
                item(key = "toggle_all_favorite_chips") {
                    FilterChip(
                        selected = showAllFavoriteChips,
                        onClick = { showAllFavoriteChips = !showAllFavoriteChips },
                        label = {
                            Text(
                                if (showAllFavoriteChips) stringResource(R.string.football_show_less)
                                else stringResource(R.string.football_show_all_favorites, favoriteTeams.size)
                            )
                        },
                        modifier = Modifier.testTag("toggle_all_favorites_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraCyan.copy(alpha = 0.2f),
                            selectedLabelColor = AuroraCyan,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = AuroraCyan,
                        ),
                    )
                }
            }
            items(visibleFavoriteChips, key = { "${it.leagueSlug}_${it.id}" }) { team ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TeamCrest(team.logoUrl, team.shortName, 24)
                        Spacer(Modifier.width(8.dp))
                        Text(team.name, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        IconButton(
                            onClick = { onRemoveFavoriteTeam(team.id) },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.football_remove_team),
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        val res = if (showUpcoming) favoriteUpcomingState else favoriteMatchesState
        val upcomingFavCount = (favoriteUpcomingState as? UiResourceState.Success)?.data?.size ?: 0
        val emptyMsg = when {
            !showUpcoming && upcomingFavCount > 0 ->
                stringResource(R.string.football_favorites_upcoming_available, upcomingFavCount)
            !showUpcoming -> stringResource(R.string.football_favorites_no_live)
            else -> stringResource(R.string.football_favorites_no_upcoming)
        }

        MatchesResourceGrid(
            resource = res,
            paginationResetKey = "${showUpcoming}_favorites",
            pinnedMatchId = pinnedMatchId,
            isWideLayout = isWideLayout,
            emptyMessage = emptyMsg,
            secondaryActionLabel = if (!showUpcoming && upcomingFavCount > 0) {
                "${stringResource(R.string.football_view_upcoming)} ($upcomingFavCount)"
            } else {
                stringResource(R.string.football_view_all_teams)
            },
            onSecondaryAction = if (!showUpcoming && upcomingFavCount > 0) {
                onSwitchToUpcoming
            } else {
                onSwitchToAllTeams
            },
            onRefresh = onRefresh,
            onPinMatch = onPinMatch,
            onInspectMatch = onInspectMatch,
        )
    }
}

@Composable
private fun MatchesResourceGrid(
    resource: UiResourceState<List<FootballMatch>>,
    paginationResetKey: String,
    pinnedMatchId: String?,
    isWideLayout: Boolean,
    emptyMessage: String,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    onRefresh: () -> Unit,
    onPinMatch: (String) -> Unit,
    onInspectMatch: (FootballMatch) -> Unit,
) {
    when (resource) {
        is UiResourceState.Idle, is UiResourceState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(color = EmeraldPulse)
                    Text(
                        text = stringResource(R.string.football_loading),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        is UiResourceState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = LiveCoral, modifier = Modifier.size(44.dp))
                    Text(
                        text = stringResource(R.string.football_error),
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    if (resource.message.isNotBlank()) {
                        Text(
                            text = resource.message,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onRefresh,
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = IslandPureBlack),
                        modifier = Modifier.testTag("football_retry_btn"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.retry), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        is UiResourceState.Success -> {
            val matches = resource.data
            if (matches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(44.dp))
                        Text(
                            text = emptyMessage,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onRefresh,
                                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("football_empty_retry_btn"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.retry), color = AuroraCyan)
                            }
                            if (secondaryActionLabel != null && onSecondaryAction != null) {
                                Button(
                                    onClick = onSecondaryAction,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = IslandPureBlack),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("football_empty_secondary_btn"),
                                ) {
                                    Text(secondaryActionLabel, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                var visibleLimit by remember(paginationResetKey) { mutableIntStateOf(MATCH_PAGE_SIZE) }
                val visibleMatches = remember(matches, visibleLimit) { matches.take(visibleLimit) }
                val gridState = rememberLazyGridState()
                val shouldLoadMore by remember(visibleMatches.size, matches.size) {
                    derivedStateOf {
                        val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        visibleMatches.size < matches.size &&
                            lastVisible >= visibleMatches.size - 4
                    }
                }
                LaunchedEffect(shouldLoadMore) {
                    if (shouldLoadMore) {
                        visibleLimit = (visibleLimit + MATCH_PAGE_SIZE).coerceAtMost(matches.size)
                    }
                }

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(if (isWideLayout) 2 else 1),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = visibleMatches,
                        key = { it.id },
                        contentType = { "match_card" },
                    ) { match ->
                        FootballMatchCard(
                            match = match,
                            isPinned = match.id == pinnedMatchId,
                            onPin = { onPinMatch(match.id) },
                            onOpenEvents = { onInspectMatch(match) },
                        )
                    }
                    if (visibleMatches.size < matches.size) {
                        item(
                            key = "load_more_matches",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "load_more_footer",
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        visibleLimit = (visibleLimit + MATCH_PAGE_SIZE).coerceAtMost(matches.size)
                                    },
                                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.football_load_more)} • ${stringResource(R.string.football_showing_count, visibleMatches.size, matches.size)}",
                                        color = AuroraCyan,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FootballMatchCard(
    match: FootballMatch,
    isPinned: Boolean,
    onPin: () -> Unit,
    onOpenEvents: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            1.dp,
            if (isPinned) EmeraldPulse.copy(alpha = 0.6f) else HairlineBorder,
        ),
        modifier = Modifier.clickable(onClick = onOpenEvents),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = match.leagueName,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                StatusPillBadge(match)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    TeamCrest(match.homeLogoUrl, match.homeShortName, 44)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = match.homeTeam,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = "${match.homeScore}  :  ${match.awayScore}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    TeamCrest(match.awayLogoUrl, match.awayShortName, 44)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = match.awayTeam,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            val goalEvents = remember(match.events) {
                match.events.filter {
                    it.type == MatchEventType.GOAL ||
                        it.type == MatchEventType.PENALTY_GOAL ||
                        it.type == MatchEventType.OWN_GOAL
                }
            }
            if (goalEvents.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    goalEvents.take(3).forEach { goal ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${goal.minute} ${goal.playerName} (${goal.teamName})",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onOpenEvents) {
                    Icon(Icons.Rounded.EventNote, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.view_events), color = AuroraCyan)
                }

                OutlinedButton(
                    onClick = onPin,
                    border = BorderStroke(1.dp, if (isPinned) EmeraldPulse else HairlineBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("pin_match_${match.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = if (isPinned) EmeraldPulse else AuroraCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (isPinned) R.string.pinned_to_island else R.string.pin_to_island),
                        color = if (isPinned) EmeraldPulse else AuroraCyan,
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchEventRow(event: MatchEvent) {
    val (icon, tint) = when (event.type) {
        MatchEventType.GOAL, MatchEventType.PENALTY_GOAL -> Icons.Rounded.SportsSoccer to EmeraldPulse
        MatchEventType.OWN_GOAL -> Icons.Rounded.SportsSoccer to LiveCoral
        MatchEventType.YELLOW_CARD -> Icons.Rounded.Square to SolarAmber
        MatchEventType.RED_CARD -> Icons.Rounded.Square to LiveCoral
        MatchEventType.SUBSTITUTION -> Icons.Rounded.SwapHoriz to AuroraCyan
        MatchEventType.OTHER -> Icons.Rounded.EventNote to AuroraCyan
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceElevated,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = event.minute.ifBlank { "•" },
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = AuroraCyan,
                modifier = Modifier.width(46.dp),
            )
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(event.playerName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                if (event.teamName.isNotBlank()) {
                    Text(event.teamName, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
    }
}
