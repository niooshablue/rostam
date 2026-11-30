package com.niooshablue.rostam

import android.graphics.RectF

class Player {
    val w = 60f
    val h = 96f
    var x = 150f
        private set
    var y = 564f
        private set
    var vx = 0f
        private set
    var vy = 0f
    var facing = 1
        private set
    var onGround = false
        private set
    var invincibleTimer = 0f
        private set
    var animTime = 0f
        private set
    var state = "idle"
        private set
    var groundPlatform: Platform? = null
        private set
    var lastGroundY = 660f
        private set

    private var jumpsLeft = 1
    private var coyoteTimer = 0f
    var attackTimer = 0f
        private set
    private var attackCooldown = 0f

    fun reset(px: Float, py: Float) {
        x = px
        y = py
        vx = 0f
        vy = 0f
        facing = 1
        onGround = false
        jumpsLeft = 1
        coyoteTimer = 0f
        attackTimer = 0f
        attackCooldown = 0f
        invincibleTimer = 0f
        animTime = 0f
        state = "idle"
        groundPlatform = null
        lastGroundY = 660f
    }

    fun respawn(px: Float, py: Float) {
        x = px
        y = py
        vx = 0f
        vy = 0f
        onGround = false
        groundPlatform = null
        invincibleTimer = 2f
        state = "fall"
    }

    fun takeDamage(fromRight: Boolean) {
        invincibleTimer = 1.5f
        vy = -450f
        x += if (fromRight) -40f else 40f
    }

    fun update(dt: Float, input: InputController, level: LevelManager, audio: AudioManager) {
        animTime += dt
        if (attackTimer > 0f) attackTimer -= dt
        if (attackCooldown > 0f) attackCooldown -= dt
        if (invincibleTimer > 0f) invincibleTimer -= dt

        val gp = groundPlatform
        if (gp != null) {
            x += gp.deltaX
            y += gp.deltaY
        }

        val move = (if (input.rightHeld) 1 else 0) - (if (input.leftHeld) 1 else 0)
        vx = move * 420f
        if (move != 0) facing = move

        if (input.jumpPressed) {
            input.jumpPressed = false
            if (onGround || coyoteTimer > 0f) {
                vy = -880f
                onGround = false
                coyoteTimer = 0f
                jumpsLeft = 1
                audio.jump()
            } else if (jumpsLeft > 0) {
                vy = -760f
                jumpsLeft--
                audio.jump()
            }
        }

        if (input.attackPressed) {
            input.attackPressed = false
            if (attackCooldown <= 0f) {
                attackTimer = 0.28f
                attackCooldown = 0.45f
                audio.attack()
            }
        }

        vy += 2300f * dt
        if (vy > 1400f) vy = 1400f

        x += vx * dt
        if (x < 0f) x = 0f
        if (x > level.width - w) x = level.width - w

        val prevBottom = y + h
        y += vy * dt
        onGround = false
        groundPlatform = null
        if (vy >= 0f) {
            for (pl in level.platforms) {
                val r = pl.rect
                if (x + w > r.left + 6f && x < r.right - 6f && prevBottom <= r.top + 10f && y + h >= r.top) {
                    y = r.top - h
                    vy = 0f
                    onGround = true
                    groundPlatform = pl
                    lastGroundY = r.top
                }
            }
        }

        if (onGround) {
            coyoteTimer = 0.08f
            jumpsLeft = 1
        } else if (coyoteTimer > 0f) {
            coyoteTimer -= dt
        }

        state = when {
            attackTimer > 0f -> "attack"
            !onGround -> if (vy < 0f) "jump" else "fall"
            move != 0 -> "run"
            else -> "idle"
        }
    }

    val rect: RectF
        get() = RectF(x, y, x + w, y + h)

    fun attackBox(): RectF? {
        if (attackTimer <= 0f) return null
        val bx = if (facing > 0) x + w - 14f else x - 76f
        return RectF(bx, y + 8f, bx + 90f, y + h - 16f)
    }
}
