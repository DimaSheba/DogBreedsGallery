package com.example.dogbreedsgallery.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.data.repository.BreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow

data class BreedListUiState(
    val breeds: List<BreedEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class BreedViewModel(
    private val repository: BreedRepository
) : ViewModel() {



    // Строка поискового запроса
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Состояние списка пород
    val breedsState: StateFlow<BreedListUiState> =
        combine(
            repository.getAllBreeds(),
            searchQuery
        ) { breeds, query ->

            val filteredBreeds = if (query.isBlank()) {
                breeds
            } else {
                breeds.filter {
                    it.name.contains(query, ignoreCase = true)
                }
            }

            BreedListUiState(
                breeds = filteredBreeds,
                isLoading = false
            )

        }.catch { exception ->
            if (exception is CancellationException) throw exception

            emit(
                BreedListUiState(
                    isLoading = false,
                    error = exception.message ?: "Не удалось получить список пород"
                )
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BreedListUiState()
        )

    // Список избранных пород
    val favoriteBreeds: StateFlow<List<BreedEntity>> =
        repository.getFavoriteBreeds()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // События для интерфейса
    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    // Фотографии выбранной породы
    private val _detailImages = MutableStateFlow<List<String>>(emptyList())
    val detailImages: StateFlow<List<String>> = _detailImages.asStateFlow()

    // Состояние загрузки фотографий
    private val _isLoadingImages = MutableStateFlow(false)
    val isLoadingImages: StateFlow<Boolean> = _isLoadingImages.asStateFlow()

    // Обновление поискового запроса
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    init {
        refreshBreeds()
    }

    // Загрузка пород с сервера
    fun refreshBreeds() {
        if (_isRefreshing.value) return

        viewModelScope.launch {
            _isRefreshing.value = true

            try {
                repository.refreshBreeds()
                _events.emit("Список пород обновлён")
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit(
                    "Ошибка загрузки: ${exception.message ?: "проверьте интернет"}"
                )
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    // Загрузка фотографий выбранной породы
    fun loadBreedImages(breedId: Int) {
        viewModelScope.launch {
            _isLoadingImages.value = true
            _detailImages.value = emptyList()

            try {
                _detailImages.value = repository.getBreedImages(breedId)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit("Не удалось загрузить фотографии")
            } finally {
                _isLoadingImages.value = false
            }
        }
    }

    // Добавление или удаление породы из избранного
    fun updateFavorite(breedId: Int, isFavorite: Boolean) {
        viewModelScope.launch {
            try {
                repository.updateFavorite(breedId, isFavorite)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _events.emit("Не удалось изменить избранное")
            }
        }
    }
    fun getBreedById(breedId: Int): Flow<BreedEntity?> {
        return repository.getBreedById(breedId)
    }
}