package com.example.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.viewmodel.BreedListUiState

@Composable
fun BreedListScreen(
    state: BreedListUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onFavoriteClick: (BreedEntity) -> Unit,
    onBreedClick: (BreedEntity) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Заголовок экрана
        Text(
            text = "Галерея собак",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Поле поиска
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Поиск породы")
            },
            placeholder = {
                Text("Например, Labrador")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Кнопка обновления
        Button(
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Обновить список")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Обработка состояния загрузки
        if (state.isLoading) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else if (state.error != null) {

            // Обработка ошибки
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.error,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(onClick = onRefresh) {
                        Text("Повторить")
                    }
                }
            }

        } else if (state.breeds.isEmpty()) {

            // Пустой список
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isNotBlank()) {
                        "Породы не найдены"
                    } else {
                        "Список пород пока пуст"
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }

        } else {

            // Список пород
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = state.breeds,
                    key = { breed -> breed.id }
                ) { breed ->

                    BreedCard(
                        breed = breed,
                        onFavoriteClick = {
                            onFavoriteClick(breed)
                        },
                        onClick = {
                            onBreedClick(breed)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BreedCard(
    breed: BreedEntity,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {

        Column {

            // Фотография собаки
            if (breed.imageUrl.isNotBlank()) {

                AsyncImage(
                    model = breed.imageUrl,
                    contentDescription = breed.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )

            } else {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Фотография отсутствует")
                }
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // Название породы
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Темперамент
                Text(
                    text = "Характер: ${breed.temperament}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Продолжительность жизни
                Text(
                    text = "Продолжительность жизни: ${breed.lifeSpan}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Страна происхождения
                Text(
                    text = "Происхождение: ${breed.origin ?: "Не указано"}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Избранное
                TextButton(
                    onClick = onFavoriteClick
                ) {
                    Text(
                        text = if (breed.isFavorite) {
                            "♥ Удалить из избранного"
                        } else {
                            "♡ В избранное"
                        }
                    )
                }
            }
        }
    }
}