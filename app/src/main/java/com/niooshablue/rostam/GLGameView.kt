package com.niooshablue.rostam

import android.content.Context
import android.opengl.GLSurfaceView

class GLGameView(context: Context, game: GameManager, overlay: OverlayView) : GLSurfaceView(context) {
    init {
        setEGLContextClientVersion(2)
        setRenderer(GLRenderer(game, overlay))
        renderMode = RENDERMODE_CONTINUOUSLY
    }
}
