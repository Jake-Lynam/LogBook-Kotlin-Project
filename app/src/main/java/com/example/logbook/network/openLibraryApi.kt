package com.example.logbook.network
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    // e.g. api/books?bibkeys=ISBN:9780141036144&format=json&jscmd=data
    @GET("api/books?format=json&jscmd=data")
    suspend fun lookup(@Query("bibkeys") bibkeys: String): Map<String, OpenLibraryBook>
}