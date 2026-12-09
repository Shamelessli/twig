package com.twig.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VideoViewportTest {
    @Test fun `wide video fits intact, crops to the window, or stretches`() {
        val fit = wideVideo(VideoScaleMode.FIT)!!
        assertEquals(120f, fit.top, 0.001f)
        assertEquals(840f, fit.height, 0.001f)
        val crop = wideVideo(VideoScaleMode.CROP)!!
        assertEquals(-274.2857f, crop.left, 0.001f)
        assertEquals(2468.5714f, crop.width, 0.001f)
        assertEquals(VideoViewport(0f, 0f, 1920f, 1080f), wideVideo(VideoScaleMode.STRETCH))
    }

    @Test fun `fitting uses display aspect ratio for non-square pixels`() {
        val anamorphic = VideoViewport.calculate(1280, 720, 720, 576, 64f / 45, VideoScaleMode.FIT, 1f)!!
        assertEquals(1280f, anamorphic.width, 0.001f)
        assertEquals(720f, anamorphic.height, 0.001f)
    }

    @Test fun `portrait crop extends an entire landscape frame past both side edges`() {
        assertEquals(
            VideoViewport(-565f, 0f, 1850f, 1200f),
            VideoViewport.calculate(720, 1200, 1850, 1200, 1f, VideoScaleMode.CROP, 1f),
        )
    }

    @Test fun `zoom covers encoded letterboxing by enlarging the centered frame`() {
        // At 1.25x, the center 80% of a full-frame video occupies the viewport.
        assertEquals(
            VideoViewport(-240f, -135f, 2400f, 1350f),
            VideoViewport.calculate(1920, 1080, 1920, 1080, 1f, VideoScaleMode.FIT, 1.25f),
        )
    }

    @Test fun `empty window or unknown video size has no picture bounds`() {
        assertNull(VideoViewport.calculate(1920, 0, 1920, 1080, 1f, VideoScaleMode.CROP, 1f))
        assertNull(VideoViewport.calculate(1920, 1080, 0, 0, 1f, VideoScaleMode.CROP, 1f))
    }

    @Test fun `remembered mode numbers still restore the same choices`() {
        assertEquals(VideoScaleMode.FIT, VideoScaleMode.fromMemo(0))
        assertEquals(VideoScaleMode.CROP, VideoScaleMode.fromMemo(1))
        assertEquals(VideoScaleMode.STRETCH, VideoScaleMode.fromMemo(2))
        assertEquals(VideoScaleMode.FIT, VideoScaleMode.STRETCH.next())
    }

    private fun wideVideo(mode: VideoScaleMode) =
        VideoViewport.calculate(1920, 1080, 1920, 840, 1f, mode, 1f)
}
