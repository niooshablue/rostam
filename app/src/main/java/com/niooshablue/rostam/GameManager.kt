package com.niooshablue.rostam

import android.content.Context
import android.graphics.Canvas
import android.graphics.RectF

class GameManager(context: Context) {
    enum class State { MENU, PLAYING, PAUSED, GAME_OVER, LEVEL_COMPLETE }

    private val save = SaveSystem(context)
    private val audio = AudioManager()
    private val camera = CameraController()
    private val input = InputController()
    private val ui = UIManager()
    private val player = Player()

    var level = LevelManager(1)
        private set
    var state = State.MENU
        private set
    var score = 0
        private set
    var hearts = 3
        private set
    var coinsCollected = 0
        private set
    var elapsed = 0f
        private set
    var levelTimeBonus = 0
        private set
    var highScore = 0
        private set

    private var respawnX = 150f
    private var respawnY = 564f

    private var viewScale = 1f
    private var viewOffX = 0f
    private var viewOffY = 0f

    init {
        highScore = save.highScore
    }

    fun update(dt: Float, w: Int, h: Int) {
        computeTransform(w, h)
        Art.time += dt
        if (state == State.PLAYING) {
            elapsed += dt
            level.update(dt)
            player.update(dt, input, level, audio)
            if (player.y > 860f) fallDeath()
            camera.follow(player, level, dt)
            checkCollectibles()
            checkEnemies()
            if (state == State.PLAYING && RectF.intersects(player.rect, level.goal)) levelComplete()
        }
    }

    fun render(c: Canvas, w: Int, h: Int) {
        computeTransform(w, h)
        c.save()
        c.translate(viewOffX, viewOffY)
        c.scale(viewScale, viewScale)
        c.clipRect(0f, 0f, 1280f, 720f)
        Art.drawBackground(c, camera.x)
        c.save()
        c.translate(-camera.x, 0f)
        Art.drawWorld(c, level)
        for (col in level.collectibles) Art.drawCollectible(c, col)
        for (e in level.enemies) Art.drawEnemy(c, e)
        Art.drawRostam(c, player)
        c.restore()
        if (state == State.MENU) {
            ui.drawMenu(c, this)
        } else {
            ui.drawHud(c, this)
            if (state == State.PLAYING) ui.drawTouchButtons(c, input) else ui.drawOverlay(c, this)
        }
        c.restore()
    }

    fun touchDown(id: Int, x: Float, y: Float) {
        when (state) {
            State.MENU -> if (ui.tapAction(x, y, state) == "play") startGame()
            State.PAUSED -> when (ui.tapAction(x, y, state)) {
                "resume" -> {
                    state = State.PLAYING
                    input.clear()
                }
                "restart" -> startGame()
                "menu" -> toMenu()
            }
            State.GAME_OVER -> when (ui.tapAction(x, y, state)) {
                "retry" -> startGame()
                "menu" -> toMenu()
            }
            State.LEVEL_COMPLETE -> if (ui.tapAction(x, y, state) == "continue") toMenu()
            State.PLAYING -> {
                if (input.onTouchDown(id, x, y) == InputController.Button.PAUSE) {
                    state = State.PAUSED
                    input.clear()
                }
            }
        }
    }

    fun touchUp(id: Int) {
        if (state == State.PLAYING) input.onTouchUp(id)
    }

    fun touchCancel() {
        input.clear()
    }

    fun toVirtual(sx: Float, sy: Float): Pair<Float, Float> =
        Pair((sx - viewOffX) / viewScale, (sy - viewOffY) / viewScale)

    fun autoPause() {
        if (state == State.PLAYING) state = State.PAUSED
        input.clear()
    }

    fun onBack(): Boolean {
        return if (state == State.PLAYING) {
            autoPause()
            true
        } else {
            false
        }
    }

    private fun startGame() {
        level = LevelManager(1)
        player.reset(150f, 564f)
        score = 0
        hearts = 3
        coinsCollected = 0
        elapsed = 0f
        levelTimeBonus = 0
        respawnX = 150f
        respawnY = 564f
        camera.x = 0f
        input.clear()
        state = State.PLAYING
    }

    private fun toMenu() {
        input.clear()
        state = State.MENU
    }

    private fun fallDeath() {
        audio.hurt()
        hearts--
        if (hearts <= 0) {
            doGameOver()
        } else {
            player.respawn(respawnX, respawnY)
        }
    }

    private fun checkCollectibles() {
        for (col in level.collectibles) {
            if (!col.alive) continue
            if (RectF.intersects(player.rect, col.rect)) {
                col.collect()
                if (col.type == 0) {
                    score += 100
                    coinsCollected++
                    audio.coin()
                } else {
                    score += 500
                    audio.treasure()
                }
            }
        }
        for (cp in level.checkpoints) {
            if (!cp.activated && player.x > cp.x) {
                cp.activate()
                respawnX = cp.x
                respawnY = 500f
                audio.treasure()
            }
        }
    }

    private fun checkEnemies() {
        val ab = player.attackBox()
        for (e in level.enemies) {
            if (!e.alive) continue
            if (ab != null && RectF.intersects(ab, e.rect)) {
                e.die()
                score += 200
                audio.enemyDefeat()
                continue
            }
            if (RectF.intersects(player.rect, e.rect)) {
                if (player.vy > 0f && player.y + player.h - e.y < 40f) {
                    e.die()
                    score += 200
                    player.vy = -620f
                    audio.enemyDefeat()
                } else if (player.invincibleTimer <= 0f) {
                    damagePlayer(e)
                }
            }
        }
    }

    private fun damagePlayer(e: Enemy) {
        hearts--
        player.takeDamage(player.x < e.x)
        audio.hurt()
        if (hearts <= 0) doGameOver()
    }

    private fun levelComplete() {
        val bonus = 1000 + (240f - elapsed).toInt().coerceAtLeast(0) * 10
        levelTimeBonus = bonus
        score += bonus
        saveHighScore()
        state = State.LEVEL_COMPLETE
        audio.victory()
    }

    private fun doGameOver() {
        saveHighScore()
        state = State.GAME_OVER
        audio.gameOver()
    }

    private fun saveHighScore() {
        if (score > highScore) {
            highScore = score
            save.highScore = score
        }
    }

    private fun computeTransform(w: Int, h: Int) {
        val scale = minOf(w / 1280f, h / 720f)
        viewScale = scale
        viewOffX = (w - 1280f * scale) / 2f
        viewOffY = (h - 720f * scale) / 2f
    }
}
