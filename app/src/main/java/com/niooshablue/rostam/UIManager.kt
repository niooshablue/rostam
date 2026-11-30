package com.niooshablue.rostam

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface

class UIManager {
    private data class UiButton(val rect: RectF, val action: String, val label: String)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        tp.textAlign = Paint.Align.CENTER
        tp.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val menuButtons = listOf(
        UiButton(RectF(470f, 470f, 810f, 565f), "play", "شروع بازی • PLAY")
    )
    private val pauseButtons = listOf(
        UiButton(RectF(400f, 250f, 880f, 330f), "resume", "ادامه • RESUME"),
        UiButton(RectF(400f, 360f, 880f, 440f), "restart", "شروع مجدد • RESTART"),
        UiButton(RectF(400f, 470f, 880f, 550f), "menu", "منوی اصلی • MENU")
    )
    private val gameOverButtons = listOf(
        UiButton(RectF(400f, 400f, 880f, 480f), "retry", "تلاش دوباره • RETRY"),
        UiButton(RectF(400f, 510f, 880f, 590f), "menu", "منوی اصلی • MENU")
    )
    private val completeButtons = listOf(
        UiButton(RectF(400f, 520f, 880f, 600f), "continue", "ادامه • CONTINUE")
    )

    private fun buttonsFor(state: GameManager.State): List<UiButton> = when (state) {
        GameManager.State.MENU -> menuButtons
        GameManager.State.PAUSED -> pauseButtons
        GameManager.State.GAME_OVER -> gameOverButtons
        GameManager.State.LEVEL_COMPLETE -> completeButtons
        else -> emptyList()
    }

    fun tapAction(x: Float, y: Float, state: GameManager.State): String? =
        buttonsFor(state).firstOrNull { it.rect.contains(x, y) }?.action

    fun drawMenu(c: Canvas, game: GameManager) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        p.color = 0x66000000.toInt()
        c.drawRect(0f, 0f, 1280f, 720f, p)
        drawFrame(c, 240f, 90f, 1040f, 660f)
        tp.textSize = 92f
        tp.color = 0xFFFFD54F.toInt()
        c.drawText("رستم", 640f, 220f, tp)
        tp.textSize = 40f
        tp.color = 0xFFFFFFFF.toInt()
        c.drawText("The Hero of Isfahan", 640f, 278f, tp)
        tp.textSize = 30f
        tp.color = 0xFF80CBC4.toInt()
        c.drawText("قهرمان اصفهان", 640f, 328f, tp)
        tp.textSize = 24f
        tp.color = 0xFFE0E0E0.toInt()
        c.drawText("High Score: ${game.highScore}", 640f, 385f, tp)
        drawButtons(c, menuButtons)
        tp.textSize = 20f
        tp.color = 0xFFB0BEC5.toInt()
        c.drawText("حرکت با دکمه‌های ← →  |  پرش با دکمه بالا  |  حمله با شمشیر", 640f, 640f, tp)
    }

    fun drawHud(c: Canvas, game: GameManager) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        var i = 0
        while (i < 3) {
            drawHeart(c, 50f + i * 52f, 55f, 20f, i < game.hearts)
            i++
        }
        tp.textSize = 30f
        tp.color = 0xFFFFFFFF.toInt()
        c.drawText("Score: ${game.score}", 640f, 60f, tp)
        tp.textSize = 22f
        tp.color = 0xFFFFD54F.toInt()
        c.drawText("Coins: ${game.coinsCollected}", 640f, 95f, tp)
        tp.textSize = 22f
        tp.color = 0xFFE0E0E0.toInt()
        c.drawText("Time: ${game.elapsed.toInt()}s", 640f, 125f, tp)
        p.color = 0x88000000.toInt()
        c.drawCircle(1215f, 60f, 40f, p)
        p.color = 0xFFFFFFFF.toInt()
        c.drawRect(1202f, 45f, 1212f, 75f, p)
        c.drawRect(1218f, 45f, 1228f, 75f, p)
    }

    fun drawTouchButtons(c: Canvas, input: InputController) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        drawArrowButton(c, 100f, 640f, true, input.leftHeld)
        drawArrowButton(c, 240f, 640f, false, input.rightHeld)
        p.color = 0x66000000.toInt()
        c.drawCircle(1170f, 640f, 64f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = 0xFFFFFFFF.toInt()
        c.drawCircle(1170f, 640f, 60f, p)
        p.style = Paint.Style.FILL
        drawUpArrow(c, 1170f, 640f)
        p.color = 0x66000000.toInt()
        c.drawCircle(1035f, 640f, 58f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = 0xFFFFFFFF.toInt()
        c.drawCircle(1035f, 640f, 54f, p)
        p.style = Paint.Style.FILL
        drawSwordIcon(c, 1035f, 640f)
    }

    private fun drawArrowButton(c: Canvas, cx: Float, cy: Float, left: Boolean, active: Boolean) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = 0x66000000.toInt()
        c.drawCircle(cx, cy, 60f, p)
        p.color = if (active) 0xFFFFD54F.toInt() else 0xFFFFFFFF.toInt()
        val dir = if (left) -1f else 1f
        val t = Path()
        t.moveTo(cx + dir * 24f, cy)
        t.lineTo(cx - dir * 10f, cy - 22f)
        t.lineTo(cx - dir * 10f, cy + 22f)
        t.close()
        c.drawPath(t, p)
    }

    private fun drawUpArrow(c: Canvas, cx: Float, cy: Float) {
        p.style = Paint.Style.FILL
        p.color = 0xFFFFFFFF.toInt()
        val t = Path()
        t.moveTo(cx, cy - 26f)
        t.lineTo(cx + 22f, cy + 4f)
        t.lineTo(cx + 8f, cy + 4f)
        t.lineTo(cx + 8f, cy + 24f)
        t.lineTo(cx - 8f, cy + 24f)
        t.lineTo(cx - 8f, cy + 4f)
        t.lineTo(cx - 22f, cy + 4f)
        t.close()
        c.drawPath(t, p)
    }

    private fun drawSwordIcon(c: Canvas, cx: Float, cy: Float) {
        p.style = Paint.Style.FILL
        c.save()
        c.translate(cx, cy)
        c.rotate(45f)
        p.color = 0xFFCFD8DC.toInt()
        c.drawRect(-4f, -30f, 4f, 12f, p)
        p.color = 0xFF8B5A2B.toInt()
        c.drawRect(-14f, 12f, 14f, 19f, p)
        c.drawRect(-4f, 19f, 4f, 32f, p)
        c.restore()
    }

    private fun drawHeart(c: Canvas, cx: Float, cy: Float, s: Float, filled: Boolean) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = if (filled) 0xFFE53935.toInt() else 0x66FFFFFF.toInt()
        c.drawCircle(cx - s * 0.45f, cy - s * 0.3f, s * 0.55f, p)
        c.drawCircle(cx + s * 0.45f, cy - s * 0.3f, s * 0.55f, p)
        val t = Path()
        t.moveTo(cx - s, cy - s * 0.1f)
        t.lineTo(cx + s, cy - s * 0.1f)
        t.lineTo(cx, cy + s * 0.9f)
        t.close()
        c.drawPath(t, p)
    }

    fun drawOverlay(c: Canvas, game: GameManager) {
        p.style = Paint.Style.FILL
        p.shader = null
        p.alpha = 255
        p.color = 0x99000000.toInt()
        c.drawRect(0f, 0f, 1280f, 720f, p)
        drawFrame(c, 300f, 120f, 980f, 660f)
        when (game.state) {
            GameManager.State.PAUSED -> {
                tp.textSize = 64f
                tp.color = 0xFFFFD54F.toInt()
                c.drawText("توقف", 640f, 200f, tp)
                tp.textSize = 34f
                tp.color = 0xFFFFFFFF.toInt()
                c.drawText("PAUSED", 640f, 240f, tp)
                drawButtons(c, pauseButtons)
            }
            GameManager.State.GAME_OVER -> {
                tp.textSize = 64f
                tp.color = 0xFFEF5350.toInt()
                c.drawText("باختی!", 640f, 210f, tp)
                tp.textSize = 36f
                tp.color = 0xFFFFFFFF.toInt()
                c.drawText("GAME OVER", 640f, 255f, tp)
                tp.textSize = 28f
                tp.color = 0xFFFFD54F.toInt()
                c.drawText("Score: ${game.score}", 640f, 320f, tp)
                drawButtons(c, gameOverButtons)
            }
            GameManager.State.LEVEL_COMPLETE -> {
                tp.textSize = 60f
                tp.color = 0xFF66BB6A.toInt()
                c.drawText("آفرین رستم!", 640f, 200f, tp)
                tp.textSize = 34f
                tp.color = 0xFFFFFFFF.toInt()
                c.drawText("LEVEL COMPLETE", 640f, 245f, tp)
                tp.textSize = 26f
                tp.color = 0xFFE0E0E0.toInt()
                c.drawText("Score: ${game.score}", 640f, 310f, tp)
                c.drawText("Time Bonus: ${game.levelTimeBonus}", 640f, 350f, tp)
                c.drawText("High Score: ${game.highScore}", 640f, 390f, tp)
                drawButtons(c, completeButtons)
            }
            else -> {}
        }
    }

    private fun drawFrame(c: Canvas, l: Float, t: Float, r: Float, b: Float) {
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 6f
        p.color = 0xFFD4A017.toInt()
        c.drawRect(l, t, r, b, p)
        p.strokeWidth = 2f
        p.color = 0xFF1FA8C9.toInt()
        c.drawRect(l + 10f, t + 10f, r - 10f, b - 10f, p)
        p.style = Paint.Style.FILL
    }

    private fun drawButtons(c: Canvas, buttons: List<UiButton>) {
        p.shader = null
        p.style = Paint.Style.FILL
        for (btn in buttons) {
            p.color = 0xFF1FA8C9.toInt()
            c.drawRoundRect(btn.rect, 18f, 18f, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = 0xFFFFD54F.toInt()
            c.drawRoundRect(btn.rect, 18f, 18f, p)
            p.style = Paint.Style.FILL
            tp.textSize = 30f
            tp.color = 0xFFFFFFFF.toInt()
            c.drawText(btn.label, btn.rect.centerX(), btn.rect.centerY() + 10f, tp)
        }
    }
}
