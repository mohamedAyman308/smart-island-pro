package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CitySearchResult
import com.example.data.model.UiResourceState
import com.example.data.model.WeatherData
import com.example.ui.components.resolveWeatherVisual
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IslandPureBlack
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WeatherScreen(
    weatherState: UiResourceState<WeatherData>,
    cityResults: List<CitySearchResult>,
    isSearchingCity: Boolean,
    hasLocationPermission: Boolean,
    onRequestLocationAndRefresh: () -> Unit,
    onSearchCity: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(stringResource(R.string.weather_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(stringResource(R.string.weather_subtitle), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }

        // City Search & GPS Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        if (it.length >= 2) onSearchCity(it)
                    },
                    placeholder = { Text(stringResource(R.string.search_city_hint), color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AuroraCyan) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchCity(query) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianSurface,
                        unfocusedContainerColor = ObsidianSurface,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("weather_city_input"),
                )
                Button(
                    onClick = { onSearchCity(query) },
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = IslandPureBlack),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(54.dp),
                ) {
                    Text(stringResource(R.string.search), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onRequestLocationAndRefresh,
                border = BorderStroke(1.dp, HairlineBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("use_gps_weather_btn"),
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.use_gps_location), color = AuroraCyan)
            }
        }

        if (isSearchingCity) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AuroraCyan, modifier = Modifier.size(28.dp))
                }
            }
        }

        if (cityResults.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Column {
                        cityResults.forEach { city ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        query = city.name
                                        onSelectCity(city)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(city.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        listOfNotNull(city.admin1, city.country).filter { it.isNotBlank() }.joinToString(", "),
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Main Weather State
        item {
            when (weatherState) {
                is UiResourceState.Idle -> {
                    WeatherPromptCard(
                        message = stringResource(R.string.weather_permission_needed),
                        hasLocationPermission = hasLocationPermission,
                        onAction = onRequestLocationAndRefresh,
                    )
                }

                is UiResourceState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AuroraCyan)
                    }
                }

                is UiResourceState.Error -> {
                    WeatherPromptCard(
                        message = stringResource(R.string.weather_error),
                        hasLocationPermission = hasLocationPermission,
                        onAction = onRequestLocationAndRefresh,
                    )
                }

                is UiResourceState.Success -> {
                    val data = weatherState.data
                    val visual = resolveWeatherVisual(data.weatherCode, data.isDay)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = ObsidianSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = listOf(data.cityName, data.countryName).filter { it.isNotBlank() }.joinToString(", "),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TextPrimary,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(visual.labelRes),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = visual.tint,
                                    )
                                }
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = stringResource(visual.labelRes),
                                    tint = visual.tint,
                                    modifier = Modifier.size(64.dp),
                                )
                            }

                            Text(
                                text = "${data.currentTempC}°C",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 54.sp,
                                color = TextPrimary,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                WeatherMetricPill(
                                    icon = Icons.Rounded.Thermostat,
                                    label = stringResource(R.string.feels_like, data.feelsLikeC),
                                    modifier = Modifier.weight(1f),
                                )
                                WeatherMetricPill(
                                    icon = Icons.Rounded.WaterDrop,
                                    label = stringResource(R.string.humidity_label, data.humidity),
                                    modifier = Modifier.weight(1f),
                                )
                                WeatherMetricPill(
                                    icon = Icons.Rounded.Air,
                                    label = stringResource(R.string.wind_label, data.windKmh),
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Text(
                                text = stringResource(R.string.hourly_forecast),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(data.hourly) { hour ->
                                    val hv = resolveWeatherVisual(hour.weatherCode, data.isDay)
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = ObsidianSurfaceElevated,
                                        border = BorderStroke(1.dp, HairlineBorder),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(hour.timeLabel, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = TextSecondary)
                                            Icon(hv.icon, contentDescription = null, tint = hv.tint, modifier = Modifier.size(24.dp))
                                            Text("${hour.tempC}°", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                                            Text("${hour.precipitationProb}%", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = AuroraCyan)
                                        }
                                    }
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
private fun WeatherMetricPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun WeatherPromptCard(
    message: String,
    hasLocationPermission: Boolean,
    onAction: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(40.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = IslandPureBlack),
            ) {
                Text(
                    stringResource(if (hasLocationPermission) R.string.retry else R.string.use_gps_location),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
