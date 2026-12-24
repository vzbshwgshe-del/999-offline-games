package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameRecordDao) {

    val gamesWithProgress: Flow<List<GameWithProgress>> = dao.observeAll().map { records ->
        val recordMap = records.associateBy { it.gameId }
        GameCatalog.allGames.map { item ->
            val rec = recordMap[item.id]
            GameWithProgress(
                item = item,
                bestScore = rec?.bestScore ?: 0,
                playCount = rec?.playCount ?: 0,
                winCount = rec?.winCount ?: 0,
                isFavorite = rec?.isFavorite ?: false,
                lastPlayedAt = rec?.lastPlayedAt ?: 0L
            )
        }
    }

    suspend fun toggleFavorite(gameId: String): Boolean {
        val current = dao.getById(gameId) ?: GameRecord(gameId = gameId)
        val updated = current.copy(isFavorite = !current.isFavorite)
        dao.upsert(updated)
        return updated.isFavorite
    }

    suspend fun markPlayed(gameId: String) {
        val current = dao.getById(gameId) ?: GameRecord(gameId = gameId)
        dao.upsert(current.copy(lastPlayedAt = System.currentTimeMillis()))
    }

    suspend fun recordResult(gameId: String, score: Int, won: Boolean): Boolean {
        val meta = GameCatalog.byId[gameId]
        val current = dao.getById(gameId) ?: GameRecord(gameId = gameId)
        val isNewBest = if (score > 0) {
            if (current.bestScore == 0) true
            else if (meta?.lowerIsBetter == true) score < current.bestScore
            else score > current.bestScore
        } else {
            false
        }
        val newBest = when {
            score <= 0 -> current.bestScore
            current.bestScore == 0 -> score
            meta?.lowerIsBetter == true -> minOf(current.bestScore, score)
            else -> maxOf(current.bestScore, score)
        }
        dao.upsert(
            current.copy(
                bestScore = newBest,
                playCount = current.playCount + 1,
                winCount = current.winCount + if (won) 1 else 0,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
        return isNewBest
    }

    suspend fun resetAllProgress() {
        dao.clearAll()
    }
}
