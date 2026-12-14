package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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

                // Получаем состояние каталога
                val breedsState by breedViewModel.breedsState
                    .collectAsStateWithLifecycle()

                // Получаем поисковую строку
                val searchQuery by breedViewModel.searchQuery
                    .collectAsStateWithLifecycle()

                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {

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
                        }
                    )
                }
            }
        }
    }
}