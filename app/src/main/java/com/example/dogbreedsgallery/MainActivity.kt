package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.screens.BreedDetailScreen
import com.example.dogbreedsgallery.ui.screens.BreedListScreen
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModel
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModelFactory

class MainActivity : ComponentActivity() {

    private val dependencies by lazy {
        AppDependencies(
            context = applicationContext,
            apiKey = BuildConfig.DOG_API_KEY
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val factory = BreedViewModelFactory(
            dependencies.breedRepository
        )

        setContent {

            DogBreedsGalleryTheme {

                val breedViewModel: BreedViewModel = viewModel(
                    factory = factory
                )

                // Состояние каталога
                val breedsState by breedViewModel.breedsState
                    .collectAsStateWithLifecycle()

                // Поисковый запрос
                val searchQuery by breedViewModel.searchQuery
                    .collectAsStateWithLifecycle()

                // Фотографии выбранной породы
                val detailImages by breedViewModel.detailImages
                    .collectAsStateWithLifecycle()

                // Состояние загрузки фотографий
                val isLoadingImages by breedViewModel.isLoadingImages
                    .collectAsStateWithLifecycle()

                // Выбранная порода
                var selectedBreed by remember {
                    mutableStateOf<BreedEntity?>(null)
                }

                // Загружаем фотографии при выборе породы
                LaunchedEffect(selectedBreed?.id) {
                    selectedBreed?.let { breed ->
                        breedViewModel.loadBreedImages(breed.id)
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {

                    if (selectedBreed == null) {

                        // Главный экран каталога
                        BreedListScreen(
                            state = breedsState,
                            searchQuery = searchQuery,

                            onSearchQueryChange = { query ->
                                breedViewModel.updateSearchQuery(query)
                            },

                            onRefresh = {
                                breedViewModel.refreshBreeds()
                            },

                            onFavoriteClick = { breed ->
                                breedViewModel.updateFavorite(
                                    breedId = breed.id,
                                    isFavorite = !breed.isFavorite
                                )
                            },

                            onBreedClick = { breed ->
                                selectedBreed = breed
                            }
                        )

                    } else {

                        // Экран подробной информации
                        BreedDetailScreen(
                            breed = selectedBreed!!,
                            imageUrls = detailImages,
                            isLoadingImages = isLoadingImages,

                            onBack = {
                                selectedBreed = null
                            },

                            onFavoriteClick = {
                                val breed = selectedBreed!!

                                val newFavoriteState = !breed.isFavorite

                                breedViewModel.updateFavorite(
                                    breedId = breed.id,
                                    isFavorite = newFavoriteState
                                )

                                selectedBreed = breed.copy(
                                    isFavorite = newFavoriteState
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}