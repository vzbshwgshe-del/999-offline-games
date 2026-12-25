package com.example.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppPreferencesTest {
    private lateinit var context: Context

    @Before
    fun clearPreferences() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("offline_games_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun `new preferences default to auto and balanced with system language`() {
        val settings = AppPreferences(context).settings.value

        assertEquals(FrameRateOption.AUTO, settings.frameRate)
        assertEquals(GraphicsQuality.BALANCED, settings.graphicsQuality)
        assertEquals(AppLanguage.SYSTEM, settings.language)
    }

    @Test
    fun `settings including language persist across instances`() {
        val preferences = AppPreferences(context)
        preferences.setSoundEnabled(false)
        preferences.setHapticsEnabled(false)
        preferences.setFrameRate(FrameRateOption.FPS_60)
        preferences.setGraphicsQuality(GraphicsQuality.HIGH)
        preferences.setLanguage(AppLanguage.HINDI)

        val settings = AppPreferences(context).settings.value

        assertFalse(settings.soundEnabled)
        assertFalse(settings.hapticsEnabled)
        assertEquals(FrameRateOption.FPS_60, settings.frameRate)
        assertEquals(GraphicsQuality.HIGH, settings.graphicsQuality)
        assertEquals(AppLanguage.HINDI, settings.language)
        assertTrue(AppPreferences.languageFrom(context) == AppLanguage.HINDI)
    }
}
