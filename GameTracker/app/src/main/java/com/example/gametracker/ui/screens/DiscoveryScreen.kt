package com.example.gametracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gametracker.ui.components.SwipeableGameCard
import com.example.gametracker.ui.viewmodel.DiscoveryState
import com.example.gametracker.ui.viewmodel.DiscoveryViewModel
import com.example.gametracker.utils.GameFilterMaps
import org.koin.androidx.compose.koinViewModel

@Composable
fun DiscoveryScreen(
    viewModel: DiscoveryViewModel = koinViewModel()
) {
    val state = viewModel.uiState

    Column(Modifier.Companion.fillMaxSize().padding(16.dp)) {
        when (state) {
            is DiscoveryState.Configuring -> {
                DiscoveryConfig(
                    viewModel = viewModel,
                    onStart = { viewModel.startDiscovery() }
                )
            }

            is DiscoveryState.Loading -> {
                Box(
                    Modifier.Companion.fillMaxSize(),
                    contentAlignment = Alignment.Companion.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is DiscoveryState.Empty -> {
                Box(
                    Modifier.Companion.fillMaxSize(),
                    contentAlignment = Alignment.Companion.Center
                ) {
                    Column(horizontalAlignment = Alignment.Companion.CenterHorizontally) {
                        Text(state.message)
                        Spacer(Modifier.Companion.height(16.dp))
                        Button(onClick = { viewModel.resetFilters() }) {
                            Text("Tentar outro filtro")
                        }
                    }
                }
            }

            is DiscoveryState.Active -> {
                Box(
                    Modifier.Companion.fillMaxSize(),
                    contentAlignment = Alignment.Companion.Center
                ) {
                    val stack = viewModel.cardStack

                    if (stack.isEmpty()) {
                        CircularProgressIndicator()
                    } else {
                        if (stack.size > 1) {
                            val nextGame = stack[stack.size - 2]
                            SwipeableGameCard(
                                game = nextGame,
                                onSwipeLeft = {},
                                onSwipeRight = {},
                                modifier = Modifier.Companion
                                    .fillMaxWidth(0.9f)
                                    .aspectRatio(0.7f)
                            )
                        }

                        val topGame = stack.last()
                        key(topGame.id) {
                            SwipeableGameCard(
                                game = topGame,
                                onSwipeLeft = { viewModel.swipeLeft(topGame) },
                                onSwipeRight = { viewModel.swipeRight(topGame) },
                                modifier = Modifier.Companion
                                    .fillMaxWidth()
                                    .aspectRatio(0.7f)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.resetFilters() },
                        modifier = Modifier.Companion.align(Alignment.Companion.TopEnd)
                    ) {
                        Text("X", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoveryConfig(
    viewModel: DiscoveryViewModel,
    onStart: () -> Unit
) {
    var expandedGenre by remember { mutableStateOf(false) }
    var expandedPlat by remember { mutableStateOf(false) }

    Column(
        Modifier.Companion.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Companion.CenterHorizontally
    ) {
        Text("Descobrir Jogos", style = MaterialTheme.typography.headlineLarge)
        Text("Escolha tags e deslize!", color = MaterialTheme.colorScheme.secondary)

        Spacer(Modifier.Companion.height(32.dp))

        Box {
            OutlinedButton(onClick = { expandedGenre = true }) {
                Text(viewModel.selectedGenre ?: "Qualquer Gênero")
            }
            DropdownMenu(expanded = expandedGenre, onDismissRequest = { expandedGenre = false }) {
                DropdownMenuItem(
                    text = { Text("Qualquer") },
                    onClick = { viewModel.selectedGenre = null; expandedGenre = false })
                GameFilterMaps.genres.keys.sorted().forEach { genre ->
                    DropdownMenuItem(
                        text = { Text(genre) },
                        onClick = { viewModel.selectedGenre = genre; expandedGenre = false }
                    )
                }
            }
        }

        Spacer(Modifier.Companion.height(16.dp))

        Box {
            OutlinedButton(onClick = { expandedPlat = true }) {
                Text(viewModel.selectedPlatform ?: "Qualquer Plataforma")
            }
            DropdownMenu(expanded = expandedPlat, onDismissRequest = { expandedPlat = false }) {
                DropdownMenuItem(
                    text = { Text("Qualquer") },
                    onClick = { viewModel.selectedPlatform = null; expandedPlat = false })
                GameFilterMaps.platforms.keys.forEach { plat ->
                    DropdownMenuItem(
                        text = { Text(plat) },
                        onClick = { viewModel.selectedPlatform = plat; expandedPlat = false }
                    )
                }
            }
        }

        Spacer(Modifier.Companion.height(48.dp))

        Button(
            onClick = onStart,
            modifier = Modifier.Companion.fillMaxWidth().height(50.dp)
        ) {
            Text("Começar a Deslizar")
        }
    }
}