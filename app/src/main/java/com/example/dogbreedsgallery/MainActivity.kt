package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.screens.BreedDetailScreen
import com.example.dogbreedsgallery.ui.screens.BreedListScreen
import com.example.dogbreedsgallery.ui.screens.FavoriteBreedsScreen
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

        val factory = BreedViewModelFactory(dependencies.breedRepository)

        setContent {
            DogBreedsGalleryTheme {

                val breedViewModel: BreedViewModel = viewModel(factory = factory)

                val breedsState by breedViewModel.breedsState.collectAsStateWithLifecycle()
                val searchQuery by breedViewModel.searchQuery.collectAsStateWithLifecycle()
                val favoriteBreeds by breedViewModel.favoriteBreeds.collectAsStateWithLifecycle()
                val detailImages by breedViewModel.detailImages.collectAsStateWithLifecycle()
                val isLoadingImages by breedViewModel.isLoadingImages.collectAsStateWithLifecycle()

                var selectedBreed by remember {
                    mutableStateOf<BreedEntity?>(null)
                }

                var showFavorites by remember {
                    mutableStateOf(false)
                }

                LaunchedEffect(selectedBreed?.id) {
                    selectedBreed?.let { breed ->
                        breedViewModel.loadBreedImages(breed.id)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    if (selectedBreed != null) {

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

                    } else {

                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            ) {

                                if (showFavorites) {

                                    FavoriteBreedsScreen(
                                        breeds = favoriteBreeds,
                                        onBreedClick = { breed ->
                                            selectedBreed = breed
                                        },
                                        onFavoriteClick = { breed ->
                                            breedViewModel.updateFavorite(
                                                breedId = breed.id,
                                                isFavorite = false
                                            )
                                        }
                                    )

                                } else {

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
                                }
                            }

                            NavigationBar {

                                NavigationBarItem(
                                    selected = !showFavorites,
                                    onClick = {
                                        showFavorites = false
                                    },
                                    icon = {},
                                    label = {
                                        Text("Каталог")
                                    }
                                )

                                NavigationBarItem(
                                    selected = showFavorites,
                                    onClick = {
                                        showFavorites = true
                                    },
                                    icon = {},
                                    label = {
                                        Text("Избранное")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}