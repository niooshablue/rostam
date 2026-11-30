package com.niooshablue.rostam

import android.graphics.RectF

class Collectible(val x: Float, val y: Float, val type: Int) {
    var alive = true
        private set
    val w = if (type == 0) 34f else 38f
    val h = if (type == 0) 34f else 44f

    val rect: RectF
        get() = RectF(x - w / 2f, y - h / 2f, x + w / 2f, y + h / 2f)

    fun collect() {
        alive = false
    }
}
