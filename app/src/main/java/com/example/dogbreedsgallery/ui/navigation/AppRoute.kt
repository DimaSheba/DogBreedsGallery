package com.example.dogbreedsgallery.ui.navigation

import androidx.navigation3.runtime.NavKey

sealed interface AppRoute : NavKey {

    data object Catalog : AppRoute

    data object Favorites : AppRoute

    data class BreedDetails(
        val breedId: Int
    ) : AppRoute

}