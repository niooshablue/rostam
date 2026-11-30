package com.niooshablue.rostam

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class GLRenderer(private val game: GameManager, private val overlay: OverlayView) : GLSurfaceView.Renderer {
    private var width = 1
    private var height = 1
    private var last = 0L
    private var timeAcc = 0f

    private val proj = FloatArray(16)
    private val viewM = FloatArray(16)
    private val vp = FloatArray(16)
    private val vpOrtho = FloatArray(16)

    private var colorProgram = 0
    private var posA = 0
    private var norA = 0
    private var vpU = 0
    private var modelU = 0
    private var colorU = 0
    private var alphaU = 0
    private var lightU = 0
    private var eyeU = 0
    private var unlitU = 0

    private var texProgram = 0
    private var tPosA = 0
    private var tUvA = 0
    private var tVpU = 0
    private var tModelU = 0
    private var tTexU = 0
    private var tAlphaU = 0
    private var tUvOffU = 0
    private var tUvScaleU = 0

    lateinit var boxMesh: Mesh
    lateinit var cylMesh: Mesh
    lateinit var sphMesh: Mesh
    lateinit var coneMesh: Mesh
    lateinit var octaMesh: Mesh
    lateinit var discMesh: Mesh
    lateinit var arcMesh: Mesh
    private var quadMesh = TexQuad()

    private var skyTex = 0
    private var skylineTex = 0
    private var arcadeTex = 0

    var brickTex = 0
    var grassTex = 0
    var waterTex = 0
    var flagOffTex = 0
    var flagOnTex = 0
    var goalTex = 0
    lateinit var rostamIdleTex: List<Int>
    lateinit var rostamRunTex: List<Int>
    lateinit var rostamAttackTex: List<Int>
    lateinit var rostamCheerTex: List<Int>
    var rostamJumpTex = 0
    var rostamFallTex = 0
    var rostamHurtTex = 0
    lateinit var divTex: List<Int>
    lateinit var flyerTex: List<Int>
    lateinit var coinTex: List<Int>
    var jewelTex = 0

    private var camNow = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.55f, 0.78f, 0.92f, 1f)
        buildPrograms()
        boxMesh = Mesh(Geo.box(1f, 1f, 1f))
        cylMesh = Mesh(Geo.cylinder(1f, 1f, 20))
        sphMesh = Mesh(Geo.sphere(1f, 10, 16))
        coneMesh = Mesh(Geo.cone(1f, 1f, 16))
        octaMesh = Mesh(Geo.octahedron(1f))
        discMesh = Mesh(Geo.discY(1f, 22))
        arcMesh = Mesh(Geo.arcBand(28f, 52f, 80f))
        quadMesh.upload()
        skyTex = loadTexture(Art.skyBitmap(), false)
        skylineTex = loadTexture(Art.skylineBitmap(), true)
        arcadeTex = loadTexture(Art.arcadeBitmap(), true)
        Sprites.init()
        brickTex = loadTexture(Sprites.brickTex, true)
        grassTex = loadTexture(Sprites.grassTex, true)
        waterTex = loadTexture(Sprites.waterTex, true)
        flagOffTex = loadTexture(Sprites.flagOffTex, false)
        flagOnTex = loadTexture(Sprites.flagOnTex, false)
        goalTex = loadTexture(Sprites.goalTex, false)
        rostamIdleTex = Sprites.rostamIdle.map { loadTexture(it, false) }
        rostamRunTex = Sprites.rostamRun.map { loadTexture(it, false) }
        rostamAttackTex = Sprites.rostamAttack.map { loadTexture(it, false) }
        rostamCheerTex = Sprites.rostamCheer.map { loadTexture(it, false) }
        rostamJumpTex = loadTexture(Sprites.rostamJump, false)
        rostamFallTex = loadTexture(Sprites.rostamFall, false)
        rostamHurtTex = loadTexture(Sprites.rostamHurt, false)
        divTex = Sprites.divFrames.map { loadTexture(it, false) }
        flyerTex = Sprites.flyerFrames.map { loadTexture(it, false) }
        coinTex = Sprites.coinFrames.map { loadTexture(it, false) }
        jewelTex = loadTexture(Sprites.jewelTex, false)
    }

    override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) {
        width = w
        height = h
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        var dt = if (last == 0L) 0.016f else (now - last) / 1_000_000_000f
        last = now
        if (dt > 0.05f) dt = 0.05f
        timeAcc += dt
        game.update(dt, width, height)
        render()
        overlay.postInvalidate()
    }

    fun draw(mesh: Mesh, model: FloatArray, color: FloatArray, alpha: Float = 1f, unlit: Boolean = false) {
        GLES20.glUseProgram(colorProgram)
        GLES20.glUniformMatrix4fv(vpU, 1, false, vp, 0)
        GLES20.glUniformMatrix4fv(modelU, 1, false, model, 0)
        GLES20.glUniform3fv(colorU, 1, color, 0)
        GLES20.glUniform1f(alphaU, alpha)
        GLES20.glUniform1f(unlitU, if (unlit) 1f else 0f)
        mesh.draw(posA, norA)
    }

    private fun render() {
        GLES20.glViewport(0, 0, width, height)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        val camX = game.camera.x
        val time = timeAcc

        Matrix.setLookAtM(viewM, 0, 640f, 360f, 1000f, 640f, 360f, 0f, 0f, 1f, 0f)
        Matrix.perspectiveM(proj, 0, 40f, width.toFloat() / height, 1f, 5000f)
        Matrix.multiplyMM(vp, 0, proj, 0, viewM, 0)
        Matrix.orthoM(vpOrtho, 0, 0f, 1280f, 720f, 0f, -1f, 1f)

        drawBackground(camX)

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(true)

        GLES20.glUseProgram(colorProgram)
        GLES20.glUniformMatrix4fv(vpU, 1, false, vp, 0)
        val light = floatArrayOf(0.4f, -0.6f, -0.68f)
        GLES20.glUniform3fv(lightU, 1, light, 0)
        val eye = floatArrayOf(640f, 360f, 1000f)
        GLES20.glUniform3fv(eyeU, 1, eye, 0)

        camNow = camX
        Models.drawScene(this, game, camX, time)
    }

    fun drawSprite(tex: Int, cx: Float, bottomY: Float, w: Float, h: Float, flipX: Boolean, alpha: Float, z: Float) {
        GLES20.glUseProgram(texProgram)
        GLES20.glUniformMatrix4fv(tVpU, 1, false, vp, 0)
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, cx - camNow - w / 2f, 720f - bottomY - h, z)
        Matrix.scaleM(m, 0, w, h, 1f)
        GLES20.glUniformMatrix4fv(tModelU, 1, false, m, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex)
        GLES20.glUniform1i(tTexU, 0)
        GLES20.glUniform1f(tAlphaU, alpha)
        GLES20.glUniform2f(tUvOffU, 0f, 1f)
        GLES20.glUniform2f(tUvScaleU, if (flipX) -1f else 1f, -1f)
        quadMesh.draw(tPosA, tUvA)
    }

    fun drawSpriteTiled(tex: Int, x: Float, y: Float, w: Float, h: Float, camX: Float, sX: Float, sY: Float, uvOffX: Float, z: Float, alpha: Float = 1f) {
        GLES20.glUseProgram(texProgram)
        GLES20.glUniformMatrix4fv(tVpU, 1, false, vp, 0)
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x - camX, 720f - y - h, z)
        Matrix.scaleM(m, 0, w, h, 1f)
        GLES20.glUniformMatrix4fv(tModelU, 1, false, m, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex)
        GLES20.glUniform1i(tTexU, 0)
        GLES20.glUniform1f(tAlphaU, alpha)
        GLES20.glUniform2f(tUvOffU, uvOffX, 1f)
        GLES20.glUniform2f(tUvScaleU, sX, -sY)
        quadMesh.draw(tPosA, tUvA)
    }

    private fun drawBackground(camX: Float) {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)
        drawQuad(skyTex, 0f, 0f, 1280f, 720f, 0f, 0f, 1f, 1f)
        drawQuad(skylineTex, 0f, 0f, 1280f + 512f, 720f, mod1(camX * 0.15f) / 512f, 0f, (1280f + 512f) / 512f, 1f)
        drawQuad(arcadeTex, 0f, 0f, 1280f + 256f, 720f, mod1(camX * 0.4f) / 256f, 0f, (1280f + 256f) / 256f, 1f)
        GLES20.glDepthMask(true)
    }

    private fun mod1(v: Float): Float {
        val r = v % 512f
        return if (r >= 0f) r else r + 512f
    }

    private fun drawQuad(tex: Int, x: Float, y: Float, w: Float, h: Float, uvOffX: Float, uvOffY: Float, uvScaleX: Float, uvScaleY: Float) {
        GLES20.glUseProgram(texProgram)
        GLES20.glUniformMatrix4fv(tVpU, 1, false, vpOrtho, 0)
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, y, 0f)
        Matrix.scaleM(m, 0, w, h, 1f)
        GLES20.glUniformMatrix4fv(tModelU, 1, false, m, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex)
        GLES20.glUniform1i(tTexU, 0)
        GLES20.glUniform1f(tAlphaU, 1f)
        GLES20.glUniform2f(tUvOffU, uvOffX, uvOffY)
        GLES20.glUniform2f(tUvScaleU, uvScaleX, uvScaleY)
        quadMesh.draw(tPosA, tUvA)
    }

    private fun loadTexture(bmp: Bitmap, repeatS: Boolean): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, if (repeatS) GLES20.GL_REPEAT else GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        bmp.recycle()
        return ids[0]
    }

    private fun compile(type: Int, src: String): Int {
        val sh = GLES20.glCreateShader(type)
        GLES20.glShaderSource(sh, src)
        GLES20.glCompileShader(sh)
        return sh
    }

    private fun buildPrograms() {
        colorProgram = buildProgram(COLOR_VS, COLOR_FS)
        posA = GLES20.glGetAttribLocation(colorProgram, "aPos")
        norA = GLES20.glGetAttribLocation(colorProgram, "aNormal")
        vpU = GLES20.glGetUniformLocation(colorProgram, "uVP")
        modelU = GLES20.glGetUniformLocation(colorProgram, "uModel")
        colorU = GLES20.glGetUniformLocation(colorProgram, "uColor")
        alphaU = GLES20.glGetUniformLocation(colorProgram, "uAlpha")
        lightU = GLES20.glGetUniformLocation(colorProgram, "uLightDir")
        eyeU = GLES20.glGetUniformLocation(colorProgram, "uEye")
        unlitU = GLES20.glGetUniformLocation(colorProgram, "uUnlit")

        texProgram = buildProgram(TEX_VS, TEX_FS)
        tPosA = GLES20.glGetAttribLocation(texProgram, "aPos")
        tUvA = GLES20.glGetAttribLocation(texProgram, "aUV")
        tVpU = GLES20.glGetUniformLocation(texProgram, "uVP")
        tModelU = GLES20.glGetUniformLocation(texProgram, "uModel")
        tTexU = GLES20.glGetUniformLocation(texProgram, "uTex")
        tAlphaU = GLES20.glGetUniformLocation(texProgram, "uAlpha")
        tUvOffU = GLES20.glGetUniformLocation(texProgram, "uUVOff")
        tUvScaleU = GLES20.glGetUniformLocation(texProgram, "uUVScale")
    }

    private fun buildProgram(vsSrc: String, fsSrc: String): Int {
        val vs = compile(GLES20.GL_VERTEX_SHADER, vsSrc)
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, fsSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        return prog
    }

    companion object {
        private const val COLOR_VS = """
            attribute vec3 aPos;
            attribute vec3 aNormal;
            uniform mat4 uVP;
            uniform mat4 uModel;
            varying vec3 vNormal;
            varying vec3 vPos;
            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vPos = wp.xyz;
                vNormal = mat3(uModel) * aNormal;
                gl_Position = uVP * wp;
            }
        """

        private const val COLOR_FS = """
            precision mediump float;
            varying vec3 vNormal;
            varying vec3 vPos;
            uniform vec3 uColor;
            uniform vec3 uLightDir;
            uniform vec3 uEye;
            uniform float uAlpha;
            uniform float uUnlit;
            void main() {
                vec3 n = normalize(vNormal);
                vec3 v = normalize(uEye - vPos);
                float diff = max(dot(n, -uLightDir), 0.0);
                float rim = pow(1.0 - max(dot(n, v), 0.0), 2.0) * 0.15;
                vec3 col = uColor * (0.52 + 0.55 * diff) + vec3(rim);
                vec3 h = normalize(-uLightDir + v);
                col += vec3(pow(max(dot(n, h), 0.0), 30.0) * 0.30);
                gl_FragColor = vec4(mix(uColor, col, 1.0 - uUnlit), uAlpha);
            }
        """

        private const val TEX_VS = """
            attribute vec3 aPos;
            attribute vec2 aUV;
            uniform mat4 uVP;
            uniform mat4 uModel;
            varying vec2 vUV;
            void main() {
                vUV = aUV;
                gl_Position = uVP * (uModel * vec4(aPos, 1.0));
            }
        """

        private const val TEX_FS = """
            precision mediump float;
            varying vec2 vUV;
            uniform sampler2D uTex;
            uniform vec2 uUVOff;
            uniform vec2 uUVScale;
            uniform float uAlpha;
            void main() {
                vec4 c = texture2D(uTex, vUV * uUVScale + uUVOff);
                gl_FragColor = vec4(c.rgb, c.a * uAlpha);
            }
        """
    }
}
