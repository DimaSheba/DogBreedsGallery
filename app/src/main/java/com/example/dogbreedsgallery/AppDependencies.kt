package com.example.dogbreedsgallery

import android.content.Context
import androidx.room.Room
import com.example.dogbreedsgallery.data.local.AppDatabase
import com.example.dogbreedsgallery.data.remote.RemoteDataSource
import com.example.dogbreedsgallery.data.remote.RetrofitClient
import com.example.dogbreedsgallery.data.repository.BreedRepository

class AppDependencies(
    context: Context,
    apiKey: String
) {

    // Создаём локальную базу данных Room
    private val database: AppDatabase =
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "dog_breeds_database"
        ).build()

    // Получаем DAO для работы с таблицей пород
    private val breedDao = database.breedDao()

    // Получаем интерфейс для обращения к API
    private val dogApiService = RetrofitClient.dogApiService

    // Создаём источник удалённых данных
    private val remoteDataSource = RemoteDataSource(
        apiService = dogApiService,
        apiKey = apiKey
    )

    // Создаём Repository
    val breedRepository = BreedRepository(
        breedDao = breedDao,
        remoteDataSource = remoteDataSource
    )
}