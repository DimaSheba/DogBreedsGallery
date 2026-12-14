package com.example.dogbreedsgallery.data.repository

import com.example.dogbreedsgallery.data.local.BreedDao
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.data.remote.RemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BreedRepository(
    private val breedDao: BreedDao,
    private val remoteDataSource: RemoteDataSource
) {

    // Получение всех пород из локальной базы
    fun getAllBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getAllBreeds()
    }

    // Поиск пород по названию
    fun searchBreeds(query: String): Flow<List<BreedEntity>> {
        return breedDao.searchBreeds(query)
    }

    // Получение избранных пород
    fun getFavoriteBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getFavoriteBreeds()
    }

    // Получение конкретной породы
    fun getBreedById(breedId: Int): Flow<BreedEntity?> {
        return breedDao.getBreedById(breedId)
    }

    // Загрузка пород с сервера и сохранение в Room
    suspend fun refreshBreeds() {
        // Получаем текущие данные из базы
        val existingBreeds = breedDao.getAllBreeds().first()

        // Сохраняем информацию об избранных породах
        val favorites = existingBreeds.associate {
            it.id to it.isFavorite
        }

        // Получаем породы с сервера
        val remoteBreeds = remoteDataSource.getBreeds()

        // Преобразуем DTO в Entity
        val breeds = remoteBreeds.map { dto ->

            BreedEntity(
                id = dto.id,
                name = dto.name,
                temperament = dto.temperament ?: "Не указан",
                origin = dto.origin,
                lifeSpan = dto.lifeSpan ?: "Не указан",
                description = dto.description,
                imageUrl = dto.image?.url ?: "",
                isFavorite = favorites[dto.id] ?: false
            )
        }

        // Сохраняем полученные данные в Room
        breedDao.insertBreeds(breeds)
    }

    // Получение дополнительных фотографий породы
    suspend fun getBreedImages(breedId: Int): List<String> {
        return remoteDataSource.getBreedImages(breedId)
            .map { it.url }
    }

    // Добавление или удаление породы из избранного
    suspend fun updateFavorite(
        breedId: Int,
        isFavorite: Boolean
    ) {
        breedDao.updateFavorite(breedId, isFavorite)
    }
}