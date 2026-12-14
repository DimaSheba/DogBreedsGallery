package com.example.dogbreedsgallery.data.remote

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface DogApiService {

    @GET("breeds")
    suspend fun getBreeds(
        @Header("x-api-key") apiKey: String
    ): List<BreedDto>

    @GET("images/search")
    suspend fun getBreedImages(
        @Header("x-api-key") apiKey: String,
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 20
    ): List<DogImageDto>
}