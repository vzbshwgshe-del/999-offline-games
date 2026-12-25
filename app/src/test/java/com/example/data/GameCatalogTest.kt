package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GameCatalogTest {
    @Test
    fun `catalog retains exactly 50 unique playable games`() {
        assertEquals(50, GameCatalog.allGames.size)
        assertEquals(50, GameCatalog.allGames.map { it.id }.toSet().size)
        assertEquals(50, GameCatalog.byId.size)
        assertFalse(GameCatalog.allGames.any { it.id == "more_games_coming_soon" })
    }
}
