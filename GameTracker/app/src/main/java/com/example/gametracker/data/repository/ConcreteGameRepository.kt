package com.example.gametracker.data.repository

import android.content.Context
import android.net.Uri
import com.example.gametracker.data.api.RawgApi
import com.example.gametracker.data.local.GameDao
import com.example.gametracker.data.local.GamePostDao
import com.example.gametracker.data.local.GamePostEntity
import com.example.gametracker.data.local.toDomain
import com.example.gametracker.data.mapper.toDomain
import com.example.gametracker.data.mapper.toEntity
import com.example.gametracker.domain.model.Game
import com.example.gametracker.domain.model.GamePost
import com.example.gametracker.domain.model.GameStatus
import com.example.gametracker.domain.repository.GameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ConcreteGameRepository(
    private val api: RawgApi,
    private val dao: GameDao,
    private val postDao: GamePostDao,
    private val context: Context,
    private val apiKey: String = "b9e45507eea746a9a1f6291707df5c8c"
) : GameRepository {

    // API
    override suspend fun searchRemoteGames(
        query: String?,
        genres: String?,
        platforms: String?,
        page: Int
    ): Result<List<Game>> {
        return try {
            val response = api.searchGames(
                apiKey = apiKey,
                query = query,
                genres = genres,
                platforms = platforms,
                page = page
            )
            val games = response.results.map { it.toDomain() }
            Result.success(games)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getGameDetailsRemote(gameId: Long): Result<Game> {
        return try {
            val dto = api.getGameDetails(id = gameId, apiKey = apiKey)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getSavedGames(): Flow<List<Game>> {
        return dao.getAllGames().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getGameByIdLocal(gameId: Long): Flow<Game?> {
        return dao.getGameByIdFlow(gameId).map { entity ->
            entity?.toDomain()
        }
    }

    override fun getGamesByStatus(status: GameStatus): Flow<List<Game>> {
        return dao.getGamesByStatus(status).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveGameToLibrary(game: Game) {
        dao.insertGame(game.toEntity())
    }

    override suspend fun updateGameStatus(gameId: Long, newStatus: GameStatus) {
        dao.updateGameStatus(gameId, newStatus)
    }

    override suspend fun updateReview(gameId: Long, rating: Int?, notes: String?) {
        dao.updateReview(gameId, rating, notes)
    }

    override suspend fun deleteGame(gameId: Long) {
        val entity = dao.getGameById(gameId)
        if (entity != null) {
            dao.deleteGame(entity)
        }
    }

    override fun getGamePosts(gameId: Long): Flow<List<GamePost>> {
        return postDao.getPostsByGameId(gameId).map { entities ->
            entities.map { entity ->
                GamePost(
                    id = entity.id,
                    gameId = entity.gameId,
                    imagePath = entity.imagePath,
                    caption = entity.caption,
                    date = entity.timestamp
                )
            }
        }
    }

    override suspend fun addGamePost(gameId: Long, imageUri: String, caption: String) {
        withContext(Dispatchers.IO) {
            try {
                val sourceUri = Uri.parse(imageUri)
                val imagesDir = File(context.filesDir, "game_timeline_images")
                if (!imagesDir.exists()) imagesDir.mkdirs()

                val fileName = "${UUID.randomUUID()}.jpg"
                val destinationFile = File(imagesDir, fileName)

                context.contentResolver.openInputStream(sourceUri)?.use { inputStream ->
                    FileOutputStream(destinationFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }

                val newPost = GamePostEntity(
                    gameId = gameId,
                    imagePath = destinationFile.absolutePath,
                    caption = caption
                )
                postDao.insertPost(newPost)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override suspend fun deleteGamePost(post: GamePost) {
        withContext(Dispatchers.IO) {
            try {
                val file = File(post.imagePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val entity = GamePostEntity(
                id = post.id,
                gameId = post.gameId,
                imagePath = post.imagePath,
                caption = post.caption,
                timestamp = post.date
            )
            postDao.deletePost(entity)
        }
    }
}