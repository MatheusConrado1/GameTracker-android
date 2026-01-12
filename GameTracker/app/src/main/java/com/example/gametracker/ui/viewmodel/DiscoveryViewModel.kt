package com.example.gametracker.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gametracker.domain.model.Game
import com.example.gametracker.domain.repository.GameRepository
import com.example.gametracker.utils.GameFilterMaps
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed class DiscoveryState {
    data object Configuring : DiscoveryState()
    data object Loading : DiscoveryState()
    data object Active : DiscoveryState()
    data class Empty(val message: String) : DiscoveryState()
}

class DiscoveryViewModel(
    private val repository: GameRepository
) : ViewModel() {

    var uiState by mutableStateOf<DiscoveryState>(DiscoveryState.Configuring)
        private set

    var cardStack by mutableStateOf<List<Game>>(emptyList())
        private set

    var selectedGenre by mutableStateOf<String?>(null)
    var selectedPlatform by mutableStateOf<String?>(null)

    private var currentPage = 1

    fun startDiscovery() {
        currentPage = Random.nextInt(1, 10)
        loadCards(isInitial = true)
    }

    fun resetFilters() {
        uiState = DiscoveryState.Configuring
        cardStack = emptyList()
    }

    fun swipeRight(game: Game) {
        viewModelScope.launch {
            repository.saveGameToLibrary(game)
            removeTopCard()
        }
    }

    fun swipeLeft(game: Game) {
        removeTopCard()
    }

    private fun removeTopCard() {
        if (cardStack.isNotEmpty()) {
            cardStack = cardStack.dropLast(1)

            if (cardStack.size <= 2) {
                loadCards(isInitial = false)
            }

            if (cardStack.isEmpty() && uiState !is DiscoveryState.Loading) {
                uiState = DiscoveryState.Empty("Acabaram os jogos desta categoria!")
            }
        }
    }

    private fun loadCards(isInitial: Boolean) {
        if (isInitial) uiState = DiscoveryState.Loading

        viewModelScope.launch {
            val genreSlug = selectedGenre?.let { GameFilterMaps.genres[it] }
            val platformId = selectedPlatform?.let { GameFilterMaps.platforms[it] }

            val result = repository.searchRemoteGames(
                query = null,
                genres = genreSlug,
                platforms = platformId,
                page = currentPage
            )

            result.onSuccess { newGames ->
                if (newGames.isEmpty()) {
                    if (isInitial) uiState = DiscoveryState.Empty("Nenhum jogo encontrado.")
                } else {
                    val shuffled = newGames.shuffled()
                    cardStack = shuffled + cardStack
                    currentPage++
                    uiState = DiscoveryState.Active
                }
            }.onFailure {
                uiState = DiscoveryState.Empty("Erro ao buscar jogos.")
            }
        }
    }
}