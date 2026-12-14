package com.example.dogbreedsgallery.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DogImageDto(
    val id: String,
    val url: String,
    val width: Int?,
    val height: Int?
)