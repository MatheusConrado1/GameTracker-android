package com.example.gametracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GamePostDao {
    // Insere um novo post
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: GamePostEntity)

    // Busca todos os posts de um jogo específico, ordenando do mais novo para o mais velho
    @Query("SELECT * FROM game_posts WHERE gameId = :gameId ORDER BY timestamp DESC")
    fun getPostsByGameId(gameId: Long): Flow<List<GamePostEntity>>

    // Deleta um post específico
    @Delete
    suspend fun deletePost(post: GamePostEntity)
}