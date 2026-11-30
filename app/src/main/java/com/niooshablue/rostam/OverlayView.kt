package com.niooshablue.rostam

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View

class OverlayView(context: Context, private val game: GameManager) : View(context) {
    private val ui = UIManager()
    private var scale = 1f
    private var offX = 0f
    private var offY = 0f

    init {
        setWillNotDraw(false)
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        computeTransform(w, h)
    }

    private fun computeTransform(w: Int, h: Int) {
        val s = minOf(w / 1280f, h / 720f)
        scale = s
        offX = (w - 1280f * s) / 2f
        offY = (h - 720f * s) / 2f
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        c.save()
        c.translate(offX, offY)
        c.scale(scale, scale)
        if (game.state == GameManager.State.MENU) {
            ui.drawMenu(c, game)
        } else {
            ui.drawHud(c, game)
            if (game.state == GameManager.State.PLAYING) {
                ui.drawTouchButtons(c, game.input)
            } else {
                ui.drawOverlay(c, game)
            }
        }
        c.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = event.actionIndex
                val v = game.toVirtual(event.getX(i), event.getY(i))
                game.touchDown(event.getPointerId(i), v.first, v.second)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val i = event.actionIndex
                game.touchUp(event.getPointerId(i))
            }
            MotionEvent.ACTION_CANCEL -> game.touchCancel()
        }
        return true
    }
}
