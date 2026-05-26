package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface ShoppingSyncApi {
    @GET("groups/{groupId}.json")
    suspend fun getGroupItems(@Path("groupId") groupId: String): Map<String, CloudShoppingItem>?

    @PUT("groups/{groupId}.json")
    suspend fun updateGroupItems(
        @Path("groupId") groupId: String,
        @Body items: Map<String, CloudShoppingItem>
    ): Map<String, CloudShoppingItem>?

    companion object {
        private const val BASE_URL = "https://family-shopping-sync-default-rtdb.europe-west1.firebasedatabase.app/"

        fun create(): ShoppingSyncApi {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(ShoppingSyncApi::class.java)
        }
    }
}
