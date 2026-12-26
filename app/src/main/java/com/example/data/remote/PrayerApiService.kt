package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = false)
data class AlAdhanTimingsResponse(
    val code: Int,
    val status: String? = null,
    val data: AlAdhanDayData? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanDayData(
    val timings: AlAdhanTimingsDto? = null,
    val date: AlAdhanDateDto? = null,
    val meta: AlAdhanMetaDto? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanTimingsDto(
    @Json(name = "Fajr") val fajr: String = "",
    @Json(name = "Sunrise") val sunrise: String = "",
    @Json(name = "Dhuhr") val dhuhr: String = "",
    @Json(name = "Asr") val asr: String = "",
    @Json(name = "Maghrib") val maghrib: String = "",
    @Json(name = "Isha") val isha: String = "",
)

@JsonClass(generateAdapter = false)
data class AlAdhanDateDto(
    val readable: String? = null,
    val timestamp: String? = null,
    val hijri: AlAdhanHijriDto? = null,
    val gregorian: AlAdhanGregorianDto? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanHijriDto(
    val date: String? = null,
    val day: String? = null,
    val year: String? = null,
    val weekday: AlAdhanWeekdayDto? = null,
    val month: AlAdhanMonthDto? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanGregorianDto(
    val date: String? = null,
    val day: String? = null,
    val year: String? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanWeekdayDto(
    val en: String? = null,
    val ar: String? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanMonthDto(
    val number: Int? = null,
    val en: String? = null,
    val ar: String? = null,
)

@JsonClass(generateAdapter = false)
data class AlAdhanMetaDto(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
)

interface AlAdhanApiService {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") dateDdMmYyyy: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("timezonestring") timezoneString: String,
    ): AlAdhanTimingsResponse
}
