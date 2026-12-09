package com.twig.app.ui

import androidx.annotation.StringRes
import com.twig.app.R

// The order is persisted by MediaPrefStore.
internal enum class VideoScaleMode(@StringRes val label: Int) {
    FIT(R.string.scale_best_fit),
    CROP(R.string.scale_crop),
    STRETCH(R.string.scale_fill);

    fun next(): VideoScaleMode = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromMemo(value: Int): VideoScaleMode = entries[value.coerceIn(entries.indices)]
    }
}

/** Picture bounds in the player, including the parts outside the window when zoomed. */
internal data class VideoViewport(val left: Float, val top: Float, val width: Float, val height: Float) {
    companion object {
        fun calculate(
            windowWidth: Int,
            windowHeight: Int,
            videoWidth: Int,
            videoHeight: Int,
            pixelRatio: Float,
            mode: VideoScaleMode,
            zoom: Float,
        ): VideoViewport? {
            if (windowWidth <= 0 || windowHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return null
            val w = windowWidth.toFloat()
            val h = windowHeight.toFloat()
            val aspect = videoWidth * pixelRatio / videoHeight
            val fitsAtWindowHeight = h * aspect <= w
            val (pictureWidth, pictureHeight) = when (mode) {
                VideoScaleMode.FIT -> if (fitsAtWindowHeight) h * aspect to h else w to w / aspect
                VideoScaleMode.CROP -> if (fitsAtWindowHeight) w to w / aspect else h * aspect to h
                VideoScaleMode.STRETCH -> w to h
            }
            val scaledWidth = pictureWidth * zoom
            val scaledHeight = pictureHeight * zoom
            return VideoViewport((w - scaledWidth) / 2, (h - scaledHeight) / 2, scaledWidth, scaledHeight)
        }
    }
}
