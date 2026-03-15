package com.example.myapplication.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.*

interface CrudCrudApi {
    @GET("{resource}")
    suspend fun getAll(@Path("resource") resource: String): List<RemoteItem>

    @POST("{resource}")
    suspend fun create(@Path("resource") resource: String, @Body item: RemoteItem): RemoteItem

    @PUT("{resource}/{id}")
    suspend fun update(
        @Path("resource") resource: String,
        @Path("id") id: String,
        @Body item: RemoteItem
    )

    @DELETE("{resource}/{id}")
    suspend fun delete(@Path("resource") resource: String, @Path("id") id: String)
}

object RetrofitClient {
    private val json = Json { ignoreUnknownKeys = true }
    
    fun getApi(apiId: String): CrudCrudApi {
        return Retrofit.Builder()
            .baseUrl("https://crudcrud.com/api/$apiId/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(CrudCrudApi::class.java)
    }
}
