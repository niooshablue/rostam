package com.niooshablue.rostam

import android.opengl.Matrix
import kotlin.math.sin

object Models {
    private fun newMat(): FloatArray {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        return m
    }

    private fun trs(tx: Float, ty: Float, tz: Float, sx: Float, sy: Float, sz: Float): FloatArray {
        val m = newMat()
        Matrix.translateM(m, 0, tx, ty, tz)
        Matrix.scaleM(m, 0, sx, sy, sz)
        return m
    }

    fun drawScene(r: GLRenderer, game: GameManager, camX: Float, time: Float) {
        drawShadows(r, game, camX)
        drawPlatforms(r, game, camX)
        drawWater(r, game.level, camX, time)
        drawCheckpoints(r, game.level, camX)
        drawGoal(r, game.level, camX)
        drawCollectibles(r, game.level, camX, time)
        drawEnemies(r, game.level, camX, time)
        drawRostam(r, game.player, camX, time)
    }

    private fun drawShadows(r: GLRenderer, game: GameManager, camX: Float) {
        val pl = game.player
        val air = (pl.lastGroundY - (pl.y + pl.h)).coerceAtLeast(0f)
        val shrink = 1f - (air / 300f).coerceAtMost(0.5f)
        drawShadow(r, pl.x + pl.w / 2f, pl.lastGroundY, 34f * shrink, 16f * shrink, 0.22f, camX)
        for (e in game.level.enemies) {
            if (!e.alive || e.type != 0) continue
            drawShadow(r, e.x + e.w / 2f, e.y + e.h, 28f, 13f, 0.20f, camX)
        }
    }

    private fun drawShadow(r: GLRenderer, x: Float, groundY: Float, sizeX: Float, sizeZ: Float, alpha: Float, camX: Float) {
        if (x < camX - 150f || x > camX + 1430f) return
        val m = trs(x - camX, 720f - groundY + 1f, -32f, sizeX, 1f, sizeZ)
        r.draw(r.discMesh, m, floatArrayOf(0.06f, 0.05f, 0.05f), alpha, unlit = true)
    }

    private fun drawPlatforms(r: GLRenderer, game: GameManager, camX: Float) {
        for (pl in game.level.platforms) {
            if (pl.x + pl.w < camX - 200f || pl.x > camX + 1480f) continue
            r.drawSpriteTiled(r.brickTex, pl.x, pl.y, pl.w, pl.h, camX, pl.w / 64f, pl.h / 64f, 0f, -40f)
            r.drawSpriteTiled(r.grassTex, pl.x, pl.y - 6f, pl.w, 16f, camX, pl.w / 32f, 1f, 0f, -38f)
        }
    }

    private fun drawWater(r: GLRenderer, level: LevelManager, camX: Float, time: Float) {
        for (pit in level.pits) {
            if (pit.right < camX - 100f || pit.left > camX + 1380f) continue
            r.drawSpriteTiled(r.waterTex, pit.left, pit.top, pit.width(), pit.height(), camX, pit.width() / 64f, pit.height() / 64f, time * 0.25f, -30f, 0.92f)
        }
    }

    private fun drawCheckpoints(r: GLRenderer, level: LevelManager, camX: Float) {
        for (cp in level.checkpoints) {
            if (cp.x < camX - 150f || cp.x > camX + 1430f) continue
            val glY = 720f - cp.groundY
            r.draw(r.boxMesh, trs(cp.x - camX, glY + 4f, -36f, 18f, 9f, 14f), floatArrayOf(0.60f, 0.47f, 0.33f), 1f)
            r.draw(r.boxMesh, trs(cp.x - camX, glY - 48f, -36f, 4f, 100f, 4f), floatArrayOf(0.42f, 0.27f, 0.15f), 1f)
            r.draw(r.boxMesh, trs(cp.x - camX, glY - 100f, -36f, 7f, 7f, 7f), floatArrayOf(0.95f, 0.71f, 0.20f), 1f)
            r.drawSprite(if (cp.activated) r.flagOnTex else r.flagOffTex, cp.x + 26f, cp.groundY - 88f, 44f, 28f, false, 1f, -35f)
        }
    }

    private fun drawGoal(r: GLRenderer, level: LevelManager, camX: Float) {
        val goal = level.goal
        if (goal.right < camX - 200f || goal.left > camX + 1480f) return
        r.drawSprite(r.goalTex, goal.centerX(), goal.bottom, 130f, 210f, false, 1f, -36f)
    }

    private fun drawCollectibles(r: GLRenderer, level: LevelManager, camX: Float, time: Float) {
        for (col in level.collectibles) {
            if (!col.alive) continue
            if (col.x < camX - 100f || col.x > camX + 1380f) continue
            val bob = 4f * sin(time * 3f + col.x * 0.05f)
            if (col.type == 0) {
                val frame = ((time * 8f).toInt()) % 4
                r.drawSprite(r.coinTex[frame], col.x + 17f, col.y + col.h + bob, 34f, 34f, false, 1f, 1f)
            } else {
                r.drawSprite(r.jewelTex, col.x + 19f, col.y + col.h + bob, 38f, 44f, false, 1f, 1f)
            }
        }
    }

    private fun drawEnemies(r: GLRenderer, level: LevelManager, camX: Float, time: Float) {
        for (e in level.enemies) {
            if (!e.alive) continue
            if (e.x + e.w < camX - 200f || e.x > camX + 1480f) continue
            if (e.type == 0) {
                val frame = ((e.animTime * 6f).toInt()) % 2
                r.drawSprite(r.divTex[frame], e.x + e.w / 2f, e.y + e.h, 72f, 84f, e.facing < 0, 1f, 2f)
            } else {
                val frame = ((e.animTime * 8f).toInt()) % 2
                r.drawSprite(r.flyerTex[frame], e.x + e.w / 2f, e.y + e.h, 64f, 56f, e.facing < 0, 1f, 2f)
            }
        }
    }

    private fun drawRostam(r: GLRenderer, p: Player, camX: Float, time: Float) {
        if (p.x + p.w < camX - 200f || p.x > camX + 1480f) return
        val blink = p.invincibleTimer > 0f && ((p.animTime * 12f).toInt() % 2 == 0)
        val alpha = if (blink) 0.45f else 1f
        val flip = p.facing < 0
        val cx = p.x + p.w / 2f
        val bottomY = p.y + p.h
        val tex: Int = when (p.state) {
            "run" -> r.rostamRunTex[((p.animTime * 12f).toInt()) % 6]
            "jump" -> r.rostamJumpTex
            "fall" -> r.rostamFallTex
            "hurt" -> r.rostamHurtTex
            "attack" -> r.rostamAttackTex[(3f * (1f - p.attackTimer / 0.28f)).toInt().coerceIn(0, 2)]
            "cheer" -> r.rostamCheerTex[((time * 3f).toInt()) % 2]
            else -> r.rostamIdleTex[((p.animTime * 2f).toInt()) % 2]
        }
        r.drawSprite(tex, cx, bottomY, 60f, 96f, flip, alpha, 4f)
    }
}
