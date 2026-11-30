package com.niooshablue.rostam

import android.graphics.RectF
import kotlin.math.sin

class Enemy(
    val type: Int,
    var x: Float,
    var y: Float,
    val patrolLeft: Float,
    val patrolRight: Float
) {
    val w = if (type == 0) 72f else 64f
    val h = if (type == 0) 84f else 56f
    var alive = true
        private set
    var facing = 1
        private set
    private var dir = 1
    private val speed = if (type == 0) 110f else 150f
    private val baseY = y
    var animTime = 0f
        private set

    val rect: RectF
        get() = RectF(x, y, x + w, y + h)

    fun update(dt: Float) {
        if (!alive) return
        animTime += dt
        x += dir * speed * dt
        if (x < patrolLeft) {
            x = patrolLeft
            dir = 1
        }
        if (x + w > patrolRight) {
            x = patrolRight - w
            dir = -1
        }
        facing = dir
        if (type == 1) y = baseY + sin(animTime * 2.5f) * 40f
    }

    fun die() {
        alive = false
    }
}
