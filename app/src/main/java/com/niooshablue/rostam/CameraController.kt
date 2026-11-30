package com.niooshablue.rostam

class CameraController {
    var x = 0f

    fun follow(player: Player, level: LevelManager, dt: Float) {
        val target = (player.x + player.w / 2f - 640f).coerceIn(0f, level.width - 1280f)
        val t = (dt * 8f).coerceAtMost(1f)
        x += (target - x) * t
        if (x < 0f) x = 0f
    }
}
