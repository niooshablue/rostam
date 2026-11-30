package com.niooshablue.rostam

import android.graphics.RectF
import kotlin.math.sin

class Platform(var x: Float, var y: Float, val w: Float, val h: Float) {
    var moveAxis = 0
    var moveRange = 0f
    var moveSpeed = 0f
    private var movePhase = 0f
    private val originX = x
    private val originY = y
    var deltaX = 0f
        private set
    var deltaY = 0f
        private set

    val rect: RectF
        get() = RectF(x, y, x + w, y + h)

    fun update(dt: Float) {
        deltaX = 0f
        deltaY = 0f
        if (moveAxis == 0) return
        movePhase += dt * moveSpeed
        val offset = sin(movePhase) * moveRange
        if (moveAxis == 1) {
            val nx = originX + offset
            deltaX = nx - x
            x = nx
        } else {
            val ny = originY + offset
            deltaY = ny - y
            y = ny
        }
    }
}
