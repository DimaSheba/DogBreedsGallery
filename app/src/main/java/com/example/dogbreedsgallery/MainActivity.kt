package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dogbreedsgallery.ui.navigation.AppNavigation
import com.example.dogbreedsgallery.ui.navigation.AppRoute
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

        val factory = BreedViewModelFactory(
            dependencies.breedRepository
        )

        setContent {
            DogBreedsGalleryTheme {

                val breedViewModel: BreedViewModel =
                    viewModel(factory = factory)
                LaunchedEffect(breedViewModel) {
                    breedViewModel.events.collect { message ->
                        android.widget.Toast.makeText(
                            this@MainActivity,
                            message,
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }

                val breedsState by breedViewModel.breedsState
                    .collectAsStateWithLifecycle()

                val isRefreshing by breedViewModel.isRefreshing
                    .collectAsStateWithLifecycle()

                val searchQuery by breedViewModel.searchQuery
                    .collectAsStateWithLifecycle()

                val favoriteBreedsState by breedViewModel.favoriteBreedsState
                    .collectAsStateWithLifecycle()

                val detailImages by breedViewModel.detailImages
                    .collectAsStateWithLifecycle()

                val isLoadingImages by breedViewModel.isLoadingImages
                    .collectAsStateWithLifecycle()

                val detailImagesError by breedViewModel.detailImagesError
                    .collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    AppNavigation(

                        // Экран каталога
                        catalogContent = { onBreedClick, onFavoritesClick ->

                            Column(
                                modifier = Modifier.fillMaxSize()
                            ) {

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                ) {

                                    BreedListScreen(
                                        state = breedsState,
                                        searchQuery = searchQuery,
                                        isRefreshing = isRefreshing,
                                        onSearchQueryChange = {
                                            breedViewModel.updateSearchQuery(it)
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
                                            onBreedClick(breed.id)
                                        }
                                    )
                                }

                                NavigationBar {
                                    NavigationBarItem(
                                        selected = true,
                                        onClick = {},
                                        icon = {},
                                        label = {
                                            Text("Каталог")
                                        }
                                    )

                                    NavigationBarItem(
                                        selected = false,
                                        onClick = onFavoritesClick,
                                        icon = {},
                                        label = {
                                            Text("Избранное")
                                        }
                                    )
                                }
                            }
                        },

                        // Экран избранного
                        favoritesContent = { onBreedClick, onCatalogClick ->

                            Column(
                                modifier = Modifier.fillMaxSize()
                            ) {

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                ) {

                                    FavoriteBreedsScreen(
                                        state = favoriteBreedsState,
                                        onBreedClick = { breed ->
                                            onBreedClick(breed.id)
                                        },
                                        onFavoriteClick = { breed ->
                                            breedViewModel.updateFavorite(
                                                breedId = breed.id,
                                                isFavorite = false
                                            )
                                        }
                                    )
                                }

                                NavigationBar {
                                    NavigationBarItem(
                                        selected = false,
                                        onClick = onCatalogClick,
                                        icon = {},
                                        label = {
                                            Text("Каталог")
                                        }
                                    )

                                    NavigationBarItem(
                                        selected = true,
                                        onClick = {},
                                        icon = {},
                                        label = {
                                            Text("Избранное")
                                        }
                                    )
                                }
                            }
                        },

                        // Экран подробной информации
                        detailContent = { breedId, onBack ->

                            val breedFlow = remember(breedId) {
                                breedViewModel.getBreedById(breedId)
                            }

                            val breed by breedFlow.collectAsState(
                                initial = null
                            )

                            LaunchedEffect(breedId) {
                                breedViewModel.loadBreedImages(breedId)
                            }

                            if (breed != null) {

                                BreedDetailScreen(
                                    breed = breed!!,
                                    imageUrls = detailImages,
                                    isLoadingImages = isLoadingImages,
                                    imageError = detailImagesError,
                                    onBack = onBack,
                                    onRetryImages = {
                                        breedViewModel.loadBreedImages(breedId)
                                    },
                                    onFavoriteClick = {
                                        breedViewModel.updateFavorite(
                                            breedId = breedId,
                                            isFavorite = !breed!!.isFavorite
                                        )
                                    }
                                )

                            } else {

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}