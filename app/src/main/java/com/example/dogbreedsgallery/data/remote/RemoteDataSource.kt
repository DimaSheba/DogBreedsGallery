package com.example.dogbreedsgallery.data.remote

class RemoteDataSource(
    private val apiService: DogApiService,
    private val apiKey: String
) {

    suspend fun getBreeds(): List<BreedDto> {
        return apiService.getBreeds(apiKey)
    }

    suspend fun getBreedImages(breedId: Int): List<DogImageDto> {
        return apiService.getBreedImages(
            apiKey = apiKey,
            breedId = breedId,
            limit = 20
        )
    }
}