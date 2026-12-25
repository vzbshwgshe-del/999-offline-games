package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FrameRatePolicyTest {
    @Test
    fun `60 hertz display only offers rates up to 60`() {
        assertEquals(
            listOf(FrameRateOption.AUTO, FrameRateOption.FPS_30, FrameRateOption.FPS_60),
            FrameRatePolicy.supportedOptions(59.94f)
        )
    }

    @Test
    fun `high refresh display caps options at 90`() {
        assertEquals(
            listOf(
                FrameRateOption.AUTO,
                FrameRateOption.FPS_30,
                FrameRateOption.FPS_60,
                FrameRateOption.FPS_90
            ),
            FrameRatePolicy.supportedOptions(120f)
        )
    }

    @Test
    fun `requested frame rate is clamped to display capability`() {
        assertEquals(60f, FrameRatePolicy.preferredRefreshRate(FrameRateOption.FPS_90, 60f))
        assertEquals(0f, FrameRatePolicy.preferredRefreshRate(FrameRateOption.AUTO, 120f))
    }
}
