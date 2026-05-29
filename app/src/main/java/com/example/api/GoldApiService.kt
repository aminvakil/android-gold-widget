package com.example.api

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class PriceDetails(
    val priceInRials: Long,
    val timestamp: String
)

data class GoldPriceResponse(
    val price: PriceDetails?,
    val history: List<Any>? = null
)

interface GoldApiService {
    @GET("gold-price/api/gold")
    suspend fun getGoldPrice(
        @Query("history") history: Boolean = false
    ): GoldPriceResponse

    companion object {
        private const val BASE_URL = "https://myket.ir/"

        fun create(): GoldApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(GoldApiService::class.java)
        }
    }
}
