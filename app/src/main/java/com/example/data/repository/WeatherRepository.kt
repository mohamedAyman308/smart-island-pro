package com.example.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.CitySearchResult
import com.example.data.model.HourlyWeatherPoint
import com.example.data.model.WeatherData
import com.example.data.remote.NetworkClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

class WeatherRepository(private val context: Context) {

    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun getDeviceCoordinates(): Pair<Double, Double>? {
        if (!hasLocationPermission()) return null
        return withContext(Dispatchers.IO) {
            val location: Location? = withTimeoutOrNull(6_000L) {
                fetchFusedCurrentLocation()
            } ?: fetchLastKnownLocation()

            location?.let { it.latitude to it.longitude }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedCurrentLocation(): Location? =
        suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        if (cont.isActive) cont.resume(loc)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
        }

    @SuppressLint("MissingPermission")
    private fun fetchLastKnownLocation(): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = lm.getProviders(true)
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.accuracy < best.accuracy) {
                best = loc
            }
        }
        return best
    }

    suspend fun fetchWeatherForCoordinates(
        latitude: Double,
        longitude: Double,
        explicitCity: String? = null,
        explicitCountry: String? = null,
        languageCode: String = "en",
    ): Result<WeatherData> = withContext(Dispatchers.IO) {
        runCatching {
            val response = NetworkClient.weatherApi.getForecast(
                latitude = latitude,
                longitude = longitude,
            )
            val current = response.current
                ?: error("Missing current weather block from Open-Meteo")

            val resolvedPlace = if (!explicitCity.isNullOrBlank()) {
                explicitCity to (explicitCountry ?: "")
            } else {
                reverseGeocode(latitude, longitude, languageCode)
            }

            val hourlyPoints = mutableListOf<HourlyWeatherPoint>()
            val hourlyDto = response.hourly
            if (hourlyDto != null) {
                val count = minOf(
                    hourlyDto.time.size,
                    hourlyDto.temperature2m.size,
                    hourlyDto.weatherCode.size,
                    12
                )
                for (i in 0 until count) {
                    val rawTime = hourlyDto.time[i]
                    val hourLabel = rawTime.substringAfter("T", rawTime).take(5)
                    hourlyPoints += HourlyWeatherPoint(
                        timeLabel = hourLabel,
                        tempC = hourlyDto.temperature2m[i].roundToInt(),
                        weatherCode = hourlyDto.weatherCode[i],
                        precipitationProb = hourlyDto.precipitationProbability?.getOrNull(i) ?: 0,
                    )
                }
            }

            WeatherData(
                cityName = resolvedPlace.first,
                countryName = resolvedPlace.second,
                latitude = response.latitude,
                longitude = response.longitude,
                currentTempC = current.temperature2m.roundToInt(),
                feelsLikeC = (current.apparentTemperature ?: current.temperature2m).roundToInt(),
                humidity = current.relativeHumidity2m ?: 0,
                windKmh = (current.windSpeed10m ?: 0.0).roundToInt(),
                weatherCode = current.weatherCode,
                isDay = (current.isDay ?: 1) == 1,
                hourly = hourlyPoints,
                updatedAtMillis = System.currentTimeMillis(),
            )
        }
    }

    suspend fun searchCities(query: String, languageCode: String): Result<List<CitySearchResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (query.isBlank()) return@runCatching emptyList()
                val res = NetworkClient.geocodingApi.searchCity(
                    query = query.trim(),
                    language = languageCode,
                )
                res.results.orEmpty().map {
                    CitySearchResult(
                        id = it.id,
                        name = it.name,
                        country = it.country.orEmpty(),
                        admin1 = it.admin1,
                        latitude = it.latitude,
                        longitude = it.longitude,
                    )
                }
            }
        }

    private suspend fun reverseGeocode(
        lat: Double,
        lon: Double,
        languageCode: String,
    ): Pair<String, String> {
        if (!Geocoder.isPresent()) {
            return String.format(Locale.US, "%.2f, %.2f", lat, lon) to ""
        }
        val geocoder = Geocoder(context, Locale.forLanguageTag(languageCode))
        val addresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses)
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(emptyList())
                        }
                    })
                }
            } ?: emptyList()
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocation(lat, lon, 1).orEmpty() }.getOrDefault(emptyList())
        }

        val addr = addresses.firstOrNull()
        val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
            ?: String.format(Locale.US, "%.2f, %.2f", lat, lon)
        val country = addr?.countryName.orEmpty()
        return city to country
    }
}
