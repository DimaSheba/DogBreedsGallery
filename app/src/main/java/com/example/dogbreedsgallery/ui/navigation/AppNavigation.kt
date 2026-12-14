package com.example.dogbreedsgallery.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay

@Composable
fun AppNavigation(
    catalogContent: @Composable (
            (Int) -> Unit,
            () -> Unit
    ) -> Unit,

    favoritesContent: @Composable (
            (Int) -> Unit,
            () -> Unit
    ) -> Unit,

    detailContent: @Composable (
        Int,
        () -> Unit
    ) -> Unit
) {

    val backStack = remember {
        mutableStateListOf<NavKey>(AppRoute.Catalog)
    }

    NavDisplay(
        backStack = backStack,

        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },

        entryProvider = entryProvider {

            entry<AppRoute.Catalog> {
                catalogContent(
                    { breedId ->
                        backStack.add(AppRoute.BreedDetails(breedId))
                    },
                    {
                        backStack.add(AppRoute.Favorites)
                    }
                )
            }

            entry<AppRoute.Favorites> {
                favoritesContent(
                    { breedId ->
                        backStack.add(AppRoute.BreedDetails(breedId))
                    },
                    {
                        backStack.add(AppRoute.Catalog)
                    }
                )
            }

            entry<AppRoute.BreedDetails> { route ->
                detailContent(
                    route.breedId,
                    {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    }
                )
            }
        }
    )
}