package com.niooshablue.rostam

import android.content.Context
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    private val game = GameManager(context)
    private var thread: Thread? = null

    @Volatile
    private var running = false

    init {
        holder.addCallback(this)
    }

    override fun run() {
        var last = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            var dt = (now - last) / 1_000_000_000f
            last = now
            if (dt > 0.05f) dt = 0.05f
            if (holder.surface.isValid) {
                val canvas = holder.lockCanvas()
                if (canvas != null) {
                    try {
                        synchronized(holder) {
                            game.update(dt, width, height)
                            game.render(canvas, width, height)
                        }
                    } finally {
                        try {
                            holder.unlockCanvasAndPost(canvas)
                        } catch (e: Exception) {
                        }
                    }
                }
            } else {
                try {
                    Thread.sleep(16)
                } catch (e: InterruptedException) {
                }
            }
        }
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

    override fun surfaceCreated(holder: SurfaceHolder) {
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopLoop()
    }

    private fun startLoop() {
        if (running) return
        running = true
        thread = Thread(this)
        thread?.start()
    }

    private fun stopLoop() {
        running = false
        val t = thread
        if (t != null && t !== Thread.currentThread()) {
            try {
                t.join()
            } catch (e: InterruptedException) {
            }
        }
        thread = null
    }

    fun autoPause() {
        game.autoPause()
    }

    fun ensureRunning() {
        if (holder.surface.isValid) startLoop()
    }

    fun handleBack(): Boolean = game.onBack()
}
