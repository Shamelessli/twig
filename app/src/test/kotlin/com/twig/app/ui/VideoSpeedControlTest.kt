package com.twig.app.ui

import org.junit.Assert.*
import org.junit.Test

class VideoSpeedControlTest {
    private val speed = VideoSpeedControl()

    @Test fun `hold starts at the configured boost and release restores the previous speed`() {
        speed.start(0f, 0f, currentSpeed = 1.25f, boost = 1.5f)
        assertEquals(1.5f, speed.activeSpeed)
        assertFalse(drag(12f, 12f))
        assertEquals(VideoSpeedControl.Release(1.25f, false), speed.finish(commit = true))
        assertNull(speed.activeSpeed)
    }

    @Test fun `swipe right then up in one hold locks the adjusted speed`() {
        start()
        assertTrue(drag(65f, 0f))
        assertEquals(2.5f, speed.activeSpeed)
        assertTrue(drag(65f, -65f))
        assertTrue(speed.previewLocked)
        assertEquals(VideoSpeedControl.Release(2.5f, true), speed.finish(commit = true))
        assertEquals(2.5f, speed.lockedSpeed)
    }

    @Test fun `adjusting while locked keeps the new speed and swiping down restores normal`() {
        lock()
        start(current = 2f)
        assertEquals(2f, speed.activeSpeed)
        assertTrue(drag(-30f, 0f))
        assertEquals(VideoSpeedControl.Release(1.75f, false), speed.finish(commit = true))
        start(current = 1.75f)
        assertTrue(drag(0f, 60f))
        assertFalse(speed.previewLocked)
        assertEquals(VideoSpeedControl.Release(1f, true), speed.finish(commit = true))
        assertNull(speed.lockedSpeed)
    }

    @Test fun `cancellation leaves the previous lock and speed intact`() {
        lock()
        start(current = 2f)
        drag(60f, 0f)
        drag(60f, 60f)
        assertEquals(VideoSpeedControl.Release(2f, false), speed.finish(commit = false))
        assertEquals(2f, speed.lockedSpeed)
    }

    @Test fun `adjustment is bounded and reverses immediately after saturation`() {
        start()
        assertTrue(drag(900f, 0f))
        assertEquals(4f, speed.activeSpeed)
        assertTrue(drag(870f, 0f))
        assertEquals(3.75f, speed.activeSpeed)
        assertTrue(drag(-900f, 0f))
        assertEquals(0.25f, speed.activeSpeed)
    }

    private fun start(current: Float = 1f) = speed.start(0f, 0f, current, boost = 2f)
    private fun drag(x: Float, y: Float) = speed.move(x, y, stepPx = 30f, lockPx = 50f)

    private fun lock() {
        start()
        drag(0f, -60f)
        speed.finish(commit = true)
    }
}
