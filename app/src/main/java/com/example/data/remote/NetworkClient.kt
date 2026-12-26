package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

private class EspnHeadshotJsonAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): EspnHeadshotDto? {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                null
            }
            JsonReader.Token.STRING -> {
                val url = reader.nextString().takeIf { it.isNotBlank() }
                url?.let { EspnHeadshotDto(href = it) }
            }
            JsonReader.Token.BEGIN_OBJECT -> {
                var href: String? = null
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "href" -> {
                            href = if (reader.peek() == JsonReader.Token.NULL) {
                                reader.nextNull<Unit>()
                                null
                            } else {
                                reader.nextString()
                            }
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
                EspnHeadshotDto(href = href)
            }
            else -> {
                reader.skipValue()
                null
            }
        }
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: EspnHeadshotDto?) {
        if (value == null) {
            writer.nullValue()
        } else {
            writer.beginObject()
            writer.name("href").value(value.href)
            writer.endObject()
        }
    }
}

object NetworkClient {
    private val moshi: Moshi = Moshi.Builder()
        .add(EspnHeadshotJsonAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .dispatcher(
            okhttp3.Dispatcher().apply {
                maxRequests = 20
                maxRequestsPerHost = 6
            }
        )
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.NONE
            }
        )
        .build()

    val weatherApi: OpenMeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    val geocodingApi: OpenMeteoGeocodingService by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoGeocodingService::class.java)
    }

    val footballApi: EspnFootballApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://site.api.espn.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(EspnFootballApiService::class.java)
    }

    val prayerApi: AlAdhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlAdhanApiService::class.java)
    }
}
