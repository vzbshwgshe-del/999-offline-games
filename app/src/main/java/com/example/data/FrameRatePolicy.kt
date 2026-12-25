package com.example.data

import kotlin.math.roundToInt

object FrameRatePolicy {
    fun supportedOptions(displayRefreshRate: Float): List<FrameRateOption> {
        val ceiling = maximumFps(displayRefreshRate)
        return buildList {
            add(FrameRateOption.AUTO)
            if (ceiling >= 30) add(FrameRateOption.FPS_30)
            if (ceiling >= 60) add(FrameRateOption.FPS_60)
            if (ceiling >= 90) add(FrameRateOption.FPS_90)
        }
    }

    fun maximumFps(displayRefreshRate: Float): Int =
        displayRefreshRate.coerceAtLeast(30f).roundToInt().coerceAtMost(90)

    fun preferredRefreshRate(option: FrameRateOption, displayRefreshRate: Float): Float {
        val requested = option.fps ?: return 0f
        return requested.coerceAtMost(maximumFps(displayRefreshRate)).toFloat()
    }
}
