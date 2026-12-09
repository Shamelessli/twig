package com.twig.app.ui

import kotlin.math.abs

/** A hold previews changes; lifting the finger commits the lock, while cancellation restores it. */
internal class VideoSpeedControl {
    private data class Hold(var x: Float, var y: Float, var speed: Float, var locked: Boolean)

    data class Release(val speed: Float, val lockChanged: Boolean)

    private var hold: Hold? = null
    private var normalSpeed = 1f
    var lockedSpeed: Float? = null
        private set

    val isHolding: Boolean get() = hold != null
    val activeSpeed: Float? get() = hold?.speed ?: lockedSpeed
    val previewLocked: Boolean get() = hold?.locked == true

    fun start(x: Float, y: Float, currentSpeed: Float, boost: Float) {
        if (lockedSpeed == null) normalSpeed = currentSpeed
        hold = Hold(x, y, lockedSpeed ?: boost, lockedSpeed != null)
    }

    fun move(x: Float, y: Float, stepPx: Float, lockPx: Float): Boolean {
        val h = hold ?: return false
        val dx = x - h.x
        val dy = y - h.y
        if (abs(dy) > abs(dx) && abs(dy) >= lockPx) {
            // Start measuring from here so a horizontal adjustment and a vertical lock
            // can both happen before the finger lifts.
            h.x = x
            h.y = y
            val locked = dy < 0
            if (locked == h.locked) return false
            h.locked = locked
            return true
        }
        if (abs(dx) < stepPx || abs(dx) < abs(dy)) return false
        val steps = (dx / stepPx).toInt()
        h.x += steps * stepPx
        h.y = y
        val speed = (h.speed + steps * 0.25f).coerceIn(0.25f, 4f)
        if (speed == h.speed) return false
        h.speed = speed
        return true
    }

    fun finish(commit: Boolean): Release? {
        val h = hold ?: return null
        hold = null
        val wasLocked = lockedSpeed != null
        if (commit) lockedSpeed = h.speed.takeIf { h.locked }
        return Release(lockedSpeed ?: normalSpeed, wasLocked != (lockedSpeed != null))
    }
}
