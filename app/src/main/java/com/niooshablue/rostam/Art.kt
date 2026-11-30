package com.niooshablue.rostam

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.sin

object Art {
    var time = 0f

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sky = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        sky.shader = LinearGradient(
            0f, 0f, 0f, 720f,
            0xFF87CEEB.toInt(), 0xFFFDEBC8.toInt(), Shader.TileMode.CLAMP
        )
    }

    private fun mod(v: Float, m: Float): Float {
        val r = v % m
        return if (r >= 0f) r else r + m
    }

    fun drawBackground(c: Canvas, camX: Float) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        c.drawRect(0f, 0f, 1280f, 720f, sky)
        p.color = 0x33FFE082.toInt()
        c.drawCircle(1060f, 130f, 82f, p)
        p.color = 0xFFFFE082.toInt()
        c.drawCircle(1060f, 130f, 52f, p)
        drawSkyline(c, camX)
        drawLandmarks(c, camX)
        drawArcade(c, camX)
    }

    private fun drawSkyline(c: Canvas, camX: Float) {
        val period = 640f
        val off = mod(-camX * 0.15f, period)
        p.color = 0xFFAFCBD9.toInt()
        var sx = off - period
        while (sx < 1280f) {
            c.drawRect(sx + 40f, 320f, sx + 62f, 560f, p)
            c.drawRect(sx + 398f, 320f, sx + 420f, 560f, p)
            c.drawArc(RectF(sx + 130f, 350f, sx + 350f, 570f), 180f, 180f, true, p)
            c.drawRect(sx + 130f, 460f, sx + 350f, 560f, p)
            sx += period
        }
        p.color = 0xFF9DBECF.toInt()
        c.drawRect(0f, 540f, 1280f, 560f, p)
    }

    private fun drawLandmarks(c: Canvas, camX: Float) {
        for (wx in floatArrayOf(1000f, 3600f, 5800f)) {
            val sx = wx - camX * 0.4f
            if (sx > -420f && sx < 1700f) drawBigDome(c, sx, 620f)
        }
    }

    private fun drawBigDome(c: Canvas, cx: Float, baseY: Float) {
        p.style = Paint.Style.FILL
        p.color = 0xFFE8CFA0.toInt()
        c.drawRect(cx - 110f, baseY - 190f, cx + 110f, baseY, p)
        c.drawRect(cx - 190f, baseY - 300f, cx - 160f, baseY, p)
        c.drawRect(cx + 160f, baseY - 300f, cx + 190f, baseY, p)
        p.color = 0xFF1FA8C9.toInt()
        c.drawRect(cx - 190f, baseY - 320f, cx - 160f, baseY - 300f, p)
        c.drawRect(cx + 160f, baseY - 320f, cx + 190f, baseY - 300f, p)
        p.color = 0xFF17A2B8.toInt()
        c.drawArc(RectF(cx - 105f, baseY - 330f, cx + 105f, baseY - 120f), 150f, 240f, true, p)
        p.color = 0xFFD4A017.toInt()
        c.drawRect(cx - 3f, baseY - 350f, cx + 3f, baseY - 320f, p)
    }

    private fun drawArcade(c: Canvas, camX: Float) {
        val period = 300f
        val off = mod(-camX * 0.4f, period)
        p.color = 0xFFE3C89A.toInt()
        c.drawRect(0f, 430f, 1280f, 700f, p)
        p.color = 0xFFD4B483.toInt()
        c.drawRect(0f, 430f, 1280f, 444f, p)
        var sx = off - period
        while (sx < 1280f) {
            val nicheL = sx + 55f
            val nicheR = sx + 215f
            val nicheT = 470f
            p.color = 0xFFB98A55.toInt()
            c.drawArc(RectF(nicheL, nicheT, nicheR, nicheT + 160f), 180f, 180f, true, p)
            c.drawRect(nicheL, nicheT + 80f, nicheR, 700f, p)
            p.color = 0xFF1FA8C9.toInt()
            c.drawRect(nicheL - 8f, nicheT - 6f, nicheR + 8f, nicheT + 6f, p)
            sx += period
        }
    }

    fun drawWorld(c: Canvas, level: LevelManager) {
        p.style = Paint.Style.FILL
        p.shader = null
        for (pit in level.pits) {
            p.color = 0xFF2E86C1.toInt()
            c.drawRect(pit, p)
            p.color = 0x66FFFFFF.toInt()
            val t = time * 2f
            var i = 0
            while (i < 5) {
                val wy = pit.top + 14f + i * 26f
                val wo = sin(t + i) * 8f
                c.drawRect(pit.left + 10f + wo, wy, pit.right - 30f + wo, wy + 5f, p)
                i++
            }
        }
        for (pl in level.platforms) drawPlatform(c, pl)
        for (cp in level.checkpoints) drawCheckpoint(c, cp)
        drawGoal(c, level.goal)
    }

    private fun drawPlatform(c: Canvas, pl: Platform) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = 0xFFD9B380.toInt()
        c.drawRect(pl.x, pl.y, pl.x + pl.w, pl.y + pl.h, p)
        p.color = 0xFFEFD9AC.toInt()
        c.drawRect(pl.x, pl.y, pl.x + pl.w, pl.y + 8f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        p.color = 0x55B98A55.toInt()
        var bx = pl.x + 32f
        val bottom = if (pl.h < 70f) pl.y + pl.h else pl.y + 70f
        while (bx < pl.x + pl.w) {
            c.drawLine(bx, pl.y + 8f, bx, bottom, p)
            bx += 32f
        }
        p.style = Paint.Style.FILL
        if (pl.h >= 16f) {
            p.color = 0xFF274472.toInt()
            var dx = pl.x + 16f
            while (dx < pl.x + pl.w - 8f) {
                val d = Path()
                d.moveTo(dx, pl.y + 2f)
                d.lineTo(dx + 6f, pl.y + 8f)
                d.lineTo(dx, pl.y + 14f)
                d.lineTo(dx - 6f, pl.y + 8f)
                d.close()
                c.drawPath(d, p)
                dx += 24f
            }
        }
    }

    private fun drawCheckpoint(c: Canvas, cp: Checkpoint) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = 0xFF8B5A2B.toInt()
        c.drawRect(cp.x - 4f, cp.groundY - 120f, cp.x + 4f, cp.groundY, p)
        p.color = if (cp.activated) 0xFFFFD54F.toInt() else 0xFF9E9E9E.toInt()
        val wave = sin(time * 4f) * 6f
        val flag = Path()
        flag.moveTo(cp.x + 4f, cp.groundY - 120f)
        flag.lineTo(cp.x + 70f, cp.groundY - 105f + wave)
        flag.lineTo(cp.x + 4f, cp.groundY - 85f)
        flag.close()
        c.drawPath(flag, p)
    }

    private fun drawGoal(c: Canvas, goal: RectF) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = 0xFFEFD9AC.toInt()
        c.drawRect(goal.left - 20f, goal.top - 30f, goal.right + 20f, goal.bottom, p)
        p.color = 0xFF274472.toInt()
        c.drawRect(goal.left - 20f, goal.top - 30f, goal.right + 20f, goal.top - 18f, p)
        p.color = 0xFF1FA8C9.toInt()
        c.drawArc(RectF(goal.left, goal.top + 40f, goal.right, goal.top + 150f), 180f, 180f, true, p)
        c.drawRect(goal.left, goal.top + 95f, goal.right, goal.bottom, p)
        p.color = 0x44FFD54F.toInt()
        c.drawRect(goal.left + 10f, goal.top + 100f, goal.right - 10f, goal.bottom, p)
    }

    fun drawRostam(c: Canvas, pl: Player) {
        p.style = Paint.Style.FILL
        p.shader = null
        val blink = pl.invincibleTimer > 0f && ((pl.animTime * 12f).toInt() % 2 == 0)
        p.alpha = if (blink) 130 else 255
        c.save()
        c.translate(pl.x + pl.w / 2f, pl.y)
        if (pl.facing < 0) c.scale(-1f, 1f)
        val runPhase = if (pl.state == "run") sin(pl.animTime * 14f) else 0f
        p.color = 0xFFB71C1C.toInt()
        c.drawRect(-26f, 30f + runPhase * 2f, -14f, 66f, p)
        val legSwing = runPhase * 10f
        p.color = 0xFF274472.toInt()
        c.drawRect(-18f + legSwing, 62f, -4f, 88f, p)
        c.drawRect(4f - legSwing, 62f, 18f, 88f, p)
        p.color = 0xFF6B4423.toInt()
        c.drawRect(-18f + legSwing, 82f, -2f, 96f, p)
        c.drawRect(2f - legSwing, 82f, 18f, 96f, p)
        p.color = 0xFFC97B2E.toInt()
        c.drawRect(-20f, 28f, 20f, 64f, p)
        p.color = 0xFF8B5A2B.toInt()
        c.drawCircle(-8f, 40f, 3f, p)
        c.drawCircle(6f, 50f, 3f, p)
        c.drawCircle(0f, 33f, 2.5f, p)
        p.color = 0xFFE8B88A.toInt()
        c.drawRect(-28f, 34f, -18f, 52f, p)
        p.color = 0xFF8B5A2B.toInt()
        c.drawCircle(-30f, 44f, 16f, p)
        p.color = 0xFFD4A017.toInt()
        c.drawCircle(-30f, 44f, 13f, p)
        p.color = 0xFFFFF8E1.toInt()
        c.drawCircle(-30f, 44f, 4f, p)
        p.color = 0xFFE8B88A.toInt()
        c.drawCircle(6f, 16f, 12f, p)
        p.color = 0xFF4E342E.toInt()
        c.drawRect(-2f, 20f, 16f, 28f, p)
        p.color = 0xFFB0BEC5.toInt()
        c.drawArc(RectF(-6f, 2f, 18f, 22f), 180f, 180f, true, p)
        c.drawRect(-6f, 12f, 18f, 16f, p)
        p.color = 0xFFB71C1C.toInt()
        val plume = Path()
        plume.moveTo(6f, 2f)
        plume.lineTo(2f, -10f)
        plume.lineTo(12f, -4f)
        plume.close()
        c.drawPath(plume, p)
        if (pl.attackTimer > 0f) {
            val prog = 1f - pl.attackTimer / 0.28f
            val ang = -70f + prog * 130f
            p.color = 0x88FFFFFF.toInt()
            c.drawArc(RectF(6f, 20f, 86f, 100f), ang - 30f, 60f, false, p)
            c.save()
            c.rotate(ang, 16f, 60f)
            p.color = 0xFFCFD8DC.toInt()
            c.drawRect(14f, 10f, 20f, 58f, p)
            p.color = 0xFF8B5A2B.toInt()
            c.drawRect(12f, 56f, 22f, 62f, p)
            c.restore()
        } else {
            p.color = 0xFF8B5A2B.toInt()
            c.drawRect(-24f, 24f, -18f, 58f, p)
        }
        c.restore()
        p.alpha = 255
    }

    fun drawEnemy(c: Canvas, e: Enemy) {
        if (!e.alive) return
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        if (e.type == 0) {
            val bob = sin(e.animTime * 8f) * 3f
            p.color = 0xFFECEFF1.toInt()
            c.drawOval(RectF(e.x, e.y + 10f + bob, e.x + e.w, e.y + e.h + bob), p)
            p.color = 0xFFCFD8DC.toInt()
            c.drawOval(RectF(e.x + 14f, e.y + 40f + bob, e.x + e.w - 14f, e.y + e.h + bob), p)
            p.color = 0xFF90A4AE.toInt()
            val h1 = Path()
            h1.moveTo(e.x + 12f, e.y + 14f + bob)
            h1.lineTo(e.x + 2f, e.y - 6f + bob)
            h1.lineTo(e.x + 22f, e.y + 8f + bob)
            h1.close()
            c.drawPath(h1, p)
            val h2 = Path()
            h2.moveTo(e.x + e.w - 12f, e.y + 14f + bob)
            h2.lineTo(e.x + e.w - 2f, e.y - 6f + bob)
            h2.lineTo(e.x + e.w - 22f, e.y + 8f + bob)
            h2.close()
            c.drawPath(h2, p)
            p.color = 0xFFE53935.toInt()
            c.drawCircle(e.x + 22f, e.y + 28f + bob, 5f, p)
            c.drawCircle(e.x + e.w - 22f, e.y + 28f + bob, 5f, p)
            p.color = 0xFF546E7A.toInt()
            c.drawRect(e.x + 24f, e.y + 42f + bob, e.x + e.w - 24f, e.y + 47f + bob, p)
        } else {
            val flap = sin(e.animTime * 10f) * 14f
            p.color = 0xFF7E57C2.toInt()
            val w1 = Path()
            w1.moveTo(e.x + 14f, e.y + 24f)
            w1.lineTo(e.x - 18f, e.y + 6f - flap)
            w1.lineTo(e.x + 16f, e.y + 34f)
            w1.close()
            c.drawPath(w1, p)
            val w2 = Path()
            w2.moveTo(e.x + e.w - 14f, e.y + 24f)
            w2.lineTo(e.x + e.w + 18f, e.y + 6f - flap)
            w2.lineTo(e.x + e.w - 16f, e.y + 34f)
            w2.close()
            c.drawPath(w2, p)
            p.color = 0xFF9575CD.toInt()
            c.drawOval(RectF(e.x + 8f, e.y + 10f, e.x + e.w - 8f, e.y + e.h), p)
            p.color = 0xFFFFEB3B.toInt()
            c.drawCircle(e.x + 24f, e.y + 22f, 4.5f, p)
            c.drawCircle(e.x + e.w - 24f, e.y + 22f, 4.5f, p)
        }
    }

    fun drawCollectible(c: Canvas, col: Collectible) {
        if (!col.alive) return
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        val bob = sin(time * 3f + col.x * 0.05f) * 4f
        val cx = col.x
        val cy = col.y + bob
        if (col.type == 0) {
            p.color = 0xFFD4A017.toInt()
            c.drawCircle(cx, cy, 17f, p)
            p.color = 0xFFFFD54F.toInt()
            c.drawCircle(cx, cy, 13f, p)
            p.color = 0xFFB8860B.toInt()
            c.drawRect(cx - 7f, cy - 7f, cx + 7f, cy + 7f, p)
            c.save()
            c.translate(cx, cy)
            c.rotate(45f)
            c.drawRect(-7f, -7f, 7f, 7f, p)
            c.restore()
        } else {
            val d = Path()
            d.moveTo(cx, cy - 22f)
            d.lineTo(cx + 16f, cy)
            d.lineTo(cx, cy + 22f)
            d.lineTo(cx - 16f, cy)
            d.close()
            p.color = 0xFF26A69A.toInt()
            c.drawPath(d, p)
            p.color = 0xFF80CBC4.toInt()
            val f = Path()
            f.moveTo(cx, cy - 14f)
            f.lineTo(cx + 8f, cy - 2f)
            f.lineTo(cx, cy + 2f)
            f.close()
            c.drawPath(f, p)
        }
    }
}
