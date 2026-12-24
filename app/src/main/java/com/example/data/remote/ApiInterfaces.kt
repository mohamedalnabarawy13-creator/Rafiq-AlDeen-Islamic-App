package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ---------- AlAdhan Prayer Times API (Method 5 = Egyptian General Authority of Survey, School 0 = Standard) ----------

interface AlAdhanApi {
    @GET("timings/{date}")
    suspend fun getTimings(
        @Path("date") ddMmYyyy: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 5,
        @Query("school") school: Int = 0,
        @Query("timezonestring") timezone: String = "Africa/Cairo"
    ): AlAdhanResponse
}

data class AlAdhanResponse(
    val code: Int? = null,
    val data: AlAdhanData? = null
)

data class AlAdhanData(
    val timings: AlAdhanTimings? = null,
    val date: AlAdhanDate? = null
)

data class AlAdhanTimings(
    @Json(name = "Fajr") val fajr: String? = null,
    @Json(name = "Sunrise") val sunrise: String? = null,
    @Json(name = "Dhuhr") val dhuhr: String? = null,
    @Json(name = "Asr") val asr: String? = null,
    @Json(name = "Maghrib") val maghrib: String? = null,
    @Json(name = "Isha") val isha: String? = null
)

data class AlAdhanDate(
    val hijri: AlAdhanHijri? = null
)

data class AlAdhanHijri(
    val day: String? = null,
    val year: String? = null,
    val month: AlAdhanHijriMonth? = null
)

data class AlAdhanHijriMonth(
    val ar: String? = null
)

// ---------- AlQuran Cloud API (Uthmani Script & Tafsir Al-Muyassar) ----------

interface QuranApi {
    @GET("surah/{number}/quran-uthmani")
    suspend fun getSurahUthmani(@Path("number") surahNumber: Int): QuranSurahResponse

    @GET("surah/{number}/ar.muyassar")
    suspend fun getSurahTafsir(@Path("number") surahNumber: Int): QuranSurahResponse

    @GET("surah/{number}/{edition}")
    suspend fun getSurahByEdition(
        @Path("number") surahNumber: Int,
        @Path("edition") edition: String
    ): QuranSurahResponse

    @GET("page/{page}/quran-uthmani")
    suspend fun getPageUthmani(@Path("page") page: Int): QuranPageResponse

    @GET("search/{keyword}/all/ar.muyassar")
    suspend fun searchQuran(@Path("keyword") keyword: String): QuranSearchResponse
}

data class QuranSurahResponse(
    val code: Int? = null,
    val data: QuranSurahData? = null
)

data class QuranSurahData(
    val number: Int? = null,
    val name: String? = null,
    val ayahs: List<QuranAyahDto> = emptyList()
)

data class QuranPageResponse(
    val code: Int? = null,
    val data: QuranPageData? = null
)

data class QuranPageData(
    val number: Int? = null,
    val ayahs: List<QuranAyahDto> = emptyList()
)

data class QuranAyahDto(
    val number: Int? = null,
    val text: String? = null,
    val numberInSurah: Int? = null,
    val juz: Int? = null,
    val hizbQuarter: Int? = null,
    val page: Int? = null,
    val surah: QuranSurahMiniDto? = null
)

data class QuranSurahMiniDto(
    val number: Int? = null,
    val name: String? = null
)

data class QuranSearchResponse(
    val code: Int? = null,
    val data: QuranSearchData? = null
)

data class QuranSearchData(
    val count: Int? = null,
    val matches: List<QuranSearchMatchDto> = emptyList()
)

data class QuranSearchMatchDto(
    val number: Int? = null,
    val text: String? = null,
    val numberInSurah: Int? = null,
    val surah: QuranSurahMiniDto? = null
)

// ---------- MP3Quran API v3 (Verified Reciters & Arabic Islamic Radios) ----------

interface Mp3QuranApi {
    @GET("reciters")
    suspend fun getReciters(@Query("language") language: String = "ar"): Mp3RecitersResponse

    @GET("radios")
    suspend fun getRadios(@Query("language") language: String = "ar"): Mp3RadiosResponse
}

data class Mp3RecitersResponse(
    val reciters: List<Mp3ReciterDto> = emptyList()
)

data class Mp3ReciterDto(
    val id: Int? = null,
    val name: String? = null,
    val moshaf: List<Mp3MoshafDto> = emptyList()
)

data class Mp3MoshafDto(
    val id: Int? = null,
    val name: String? = null,
    val server: String? = null,
    @Json(name = "surah_total") val surahTotal: Int? = null,
    @Json(name = "surah_list") val surahList: String? = null
)

data class Mp3RadiosResponse(
    val radios: List<Mp3RadioDto> = emptyList()
)

data class Mp3RadioDto(
    val id: Int? = null,
    val name: String? = null,
    val url: String? = null
)
