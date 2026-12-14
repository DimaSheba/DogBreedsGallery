package com.example.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.dogbreedsgallery.data.local.BreedEntity

@Composable
fun BreedDetailScreen(
    breed: BreedEntity,
    imageUrls: List<String>,
    isLoadingImages: Boolean,
    imageError: String?,
    onBack: () -> Unit,
    onRetryImages: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBack) {
                Text("Назад")
            }

            IconButton(onClick = onFavoriteClick) {
                Text(
                    text = if (breed.isFavorite) "♥" else "♡",
                    color = if (breed.isFavorite) {
                        androidx.compose.ui.graphics.Color.Red
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = breed.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Состояния галереи фотографий
        when {
            isLoadingImages -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            imageError != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Не удалось загрузить фотографии",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = imageError,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(onClick = onRetryImages) {
                        Text("Повторить")
                    }
                }
            }

            imageUrls.isNotEmpty() -> {
                val pagerState = rememberPagerState(
                    pageCount = { imageUrls.size }
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) { page ->
                    AsyncImage(
                        model = imageUrls[page],
                        contentDescription = "Фотография породы ${breed.name}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Text(
                    text = "Фото ${pagerState.currentPage + 1} из ${imageUrls.size}",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            breed.imageUrl.isNotBlank() -> {
                AsyncImage(
                    model = breed.imageUrl,
                    contentDescription = "Фотография породы ${breed.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentScale = ContentScale.Crop
                )
            }

            else -> {
                Text(
                    text = "Фотографии отсутствуют",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        DetailItem(
            title = "Происхождение",
            value = breed.origin ?: "Не указано"
        )

        DetailItem(
            title = "Темперамент",
            value = breed.temperament
        )

        DetailItem(
            title = "Продолжительность жизни",
            value = breed.lifeSpan
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Описание",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = breed.description?.takeIf { it.isNotBlank() }
                ?: "Описание для этой породы пока отсутствует.",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun DetailItem(
    title: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}