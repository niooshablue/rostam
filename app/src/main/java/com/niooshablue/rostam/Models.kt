package com.niooshablue.rostam

import android.opengl.Matrix
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object Models {
    private fun sinD(deg: Float): Float = sin(Math.toRadians(deg.toDouble())).toFloat()
    private fun cosD(deg: Float): Float = cos(Math.toRadians(deg.toDouble())).toFloat()

    private fun newMat(): FloatArray {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        return m
    }

    private fun trs(tx: Float, ty: Float, tz: Float, rz: Float, ry: Float, rx: Float, sx: Float, sy: Float, sz: Float): FloatArray {
        val m = newMat()
        Matrix.translateM(m, 0, tx, ty, tz)
        if (rz != 0f) Matrix.rotateM(m, 0, rz, 0f, 0f, 1f)
        if (ry != 0f) Matrix.rotateM(m, 0, ry, 0f, 1f, 0f)
        if (rx != 0f) Matrix.rotateM(m, 0, rx, 1f, 0f, 0f)
        Matrix.scaleM(m, 0, sx, sy, sz)
        return m
    }

    private fun mul(a: FloatArray, b: FloatArray): FloatArray {
        val r = FloatArray(16)
        Matrix.multiplyMM(r, 0, a, 0, b, 0)
        return r
    }

    private val SKIN = floatArrayOf(0.91f, 0.72f, 0.54f)
    private val VEST = floatArrayOf(0.79f, 0.48f, 0.18f)
    private val SPOT = floatArrayOf(0.50f, 0.31f, 0.14f)
    private val PANTS = floatArrayOf(0.15f, 0.27f, 0.45f)
    private val BOOTS = floatArrayOf(0.42f, 0.27f, 0.14f)
    private val STEEL = floatArrayOf(0.69f, 0.75f, 0.78f)
    private val GOLD = floatArrayOf(0.83f, 0.63f, 0.09f)
    private val GOLD_DARK = floatArrayOf(0.62f, 0.45f, 0.05f)
    private val RED = floatArrayOf(0.72f, 0.11f, 0.11f)
    private val BLADE = floatArrayOf(0.82f, 0.86f, 0.88f)
    private val BROWN = floatArrayOf(0.55f, 0.35f, 0.17f)
    private val DARK = floatArrayOf(0.15f, 0.13f, 0.12f)
    private val WHITE = floatArrayOf(0.95f, 0.95f, 0.95f)
    private val DIV_BODY = floatArrayOf(0.93f, 0.94f, 0.96f)
    private val DIV_BELLY = floatArrayOf(0.81f, 0.84f, 0.88f)
    private val DIV_HORN = floatArrayOf(0.56f, 0.64f, 0.70f)
    private val RED_EYE = floatArrayOf(0.85f, 0.20f, 0.15f)
    private val PURPLE = floatArrayOf(0.59f, 0.46f, 0.82f)
    private val PURPLE_DARK = floatArrayOf(0.44f, 0.32f, 0.66f)
    private val YELLOW = floatArrayOf(0.98f, 0.84f, 0.26f)
    private val TEAL = floatArrayOf(0.15f, 0.65f, 0.60f)
    private val TEAL_LIGHT = floatArrayOf(0.50f, 0.85f, 0.79f)
    private val SAND = floatArrayOf(0.85f, 0.70f, 0.50f)
    private val SAND_TOP = floatArrayOf(0.93f, 0.85f, 0.66f)
    private val TURQUOISE = floatArrayOf(0.12f, 0.66f, 0.79f)
    private val INDIGO = floatArrayOf(0.15f, 0.27f, 0.45f)
    private val WATER = floatArrayOf(0.18f, 0.53f, 0.76f)
    private val STONE = floatArrayOf(0.55f, 0.35f, 0.17f)

    private fun limb(r: GLRenderer, base: FloatArray, ax: Float, ay: Float, az: Float, bx: Float, by: Float, bz: Float, rad: Float, color: FloatArray, alpha: Float) {
        val dx = bx - ax
        val dy = by - ay
        val len = kotlin.math.sqrt(dx * dx + dy * dy)
        val ang = Math.toDegrees(Math.atan2((-dx).toDouble(), dy.toDouble())).toFloat()
        val m = trs(ax, ay, az, ang, 0f, 0f, rad, len, rad)
        r.draw(r.cylMesh, mul(base, m), color, alpha)
    }

    private fun sphereAt(r: GLRenderer, base: FloatArray, x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, color: FloatArray, alpha: Float) {
        val m = trs(x, y, z, 0f, 0f, 0f, sx, sy, sz)
        r.draw(r.sphMesh, mul(base, m), color, alpha)
    }

    private fun boxAt(r: GLRenderer, base: FloatArray, x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, color: FloatArray, alpha: Float, rz: Float = 0f, ry: Float = 0f, rx: Float = 0f) {
        val m = trs(x, y, z, rz, ry, rx, sx, sy, sz)
        r.draw(r.boxMesh, mul(base, m), color, alpha)
    }

    fun drawRostam(r: GLRenderer, pl: Player, camX: Float, time: Float) {
        if (pl.x + pl.w < camX - 200f || pl.x > camX + 1480f) return
        val blink = pl.invincibleTimer > 0f && ((pl.animTime * 12f).toInt() % 2 == 0)
        val alpha = if (blink) 0.45f else 1f
        val base = trs(pl.x + pl.w / 2f - camX, 720f - (pl.y + pl.h), 0f, 0f, if (pl.facing < 0) 180f else 0f, 0f, 1f, 1f, 1f)
        val t = pl.animTime
        val st = pl.state

        var hipA = 0f
        var kneeA = 0.15f
        var hipB = 0f
        var kneeB = 0.15f
        var armA = 0.12f + 4f * sin(time * 2.4f)
        var armB = -0.12f - 4f * sin(time * 2.4f)
        var elbowA = 0.5f
        var elbowB = 0.5f
        var lean = 0f
        var bob = 0f
        var breathe = 1f + 0.025f * sin(time * 2.4f)
        var capeWave = 0.10f * sin(time * 1.8f)

        when (st) {
            "run" -> {
                val ph = t * 13f
                val s = sin(ph)
                hipA = 32f * s
                hipB = -32f * s
                kneeA = (28f + 28f * sin(ph + 80f)).coerceAtLeast(8f)
                kneeB = (28f + 28f * sin(ph + 260f)).coerceAtLeast(8f)
                armA = -34f * s
                armB = 34f * s
                elbowA = 45f
                elbowB = 45f
                lean = -7f
                bob = abs(sin(ph)) * 2.5f
                capeWave = 0.5f * s
            }
            "jump" -> {
                hipA = 40f
                kneeA = 75f
                hipB = -20f
                kneeB = 25f
                armA = 150f
                armB = 128f
                elbowA = 60f
                elbowB = 50f
                lean = -5f
            }
            "fall" -> {
                hipA = 26f
                kneeA = 30f
                hipB = -30f
                kneeB = 18f
                armA = 168f
                armB = 150f
                elbowA = 40f
                elbowB = 35f
                lean = 4f
                capeWave = -0.6f
            }
            "attack" -> {
                hipA = 14f
                kneeA = 20f
                hipB = -14f
                kneeB = 12f
                armB = 50f
                elbowB = 60f
                lean = -6f
            }
        }

        val torsoM = trs(0f, 52f + bob, 0f, lean, 0f, 0f, 28f, 30f * breathe, 20f)
        r.draw(r.boxMesh, mul(base, torsoM), VEST, alpha)
        val belt = trs(0f, 40f + bob, 0f, lean, 0f, 0f, 30f, 5f, 22f)
        r.draw(r.boxMesh, mul(base, belt), BROWN, alpha)
        sphereAt(r, mul(base, trs(0f, 52f + bob, 0f, lean, 0f, 0f, 1f, 1f, 1f)), -6f, 6f, 10.4f, 2.2f, 2.2f, 1.5f, SPOT, alpha)
        sphereAt(r, mul(base, trs(0f, 52f + bob, 0f, lean, 0f, 0f, 1f, 1f, 1f)), 6f, -3f, 10.4f, 2.2f, 2.2f, 1.5f, SPOT, alpha)
        sphereAt(r, mul(base, trs(0f, 52f + bob, 0f, lean, 0f, 0f, 1f, 1f, 1f)), 1f, 12f, 10.4f, 1.8f, 1.8f, 1.2f, SPOT, alpha)
        sphereAt(r, mul(base, trs(0f, 52f + bob, 0f, lean, 0f, 0f, 1f, 1f, 1f)), -2f, -9f, 10.4f, 2.2f, 2.2f, 1.5f, SPOT, alpha)

        val cape = trs(-15f, 50f + bob, -8f, capeWave, 0f, 0f, 4f, 34f, 16f)
        r.draw(r.boxMesh, mul(base, cape), RED, alpha)

        leg(base, r, -5.5f, hipB, kneeB, bob, alpha)
        leg(base, r, 5.5f, hipA, kneeA, bob, alpha)

        sphereAt(r, base, 2f, 66f + bob, -11f, 6f, 6f, 6f, STEEL, alpha)
        sphereAt(r, base, 2f, 66f + bob, 11f, 6f, 6f, 6f, STEEL, alpha)

        val headY = 78f + bob * 1.2f + 0.5f * sin(time * 2.4f)
        sphereAt(r, base, 2f, headY, 0f, 10f, 10f, 10f, SKIN, alpha)
        sphereAt(r, base, 9.6f, headY + 2.5f, 3.4f, 1.7f, 1.7f, 1.7f, DARK, alpha)
        sphereAt(r, base, 9.6f, headY + 2.5f, -3.4f, 1.7f, 1.7f, 1.7f, DARK, alpha)
        boxAt(r, base, 7.5f, headY - 8f, 0f, 7f, 6f, 13f, DARK, alpha)
        val helm = trs(2f, headY + 9f, 0f, 0f, 0f, 0f, 11.5f, 9f, 11.5f)
        r.draw(r.cylMesh, mul(base, helm), STEEL, alpha)
        val tip = trs(2f, headY + 15f, 0f, 0f, 0f, 0f, 3.5f, 7f, 3.5f)
        r.draw(r.coneMesh, mul(base, tip), GOLD, alpha)
        boxAt(r, base, -4f, headY + 17f, 0f, 13f, 4f, 4f, RED, alpha, rz = 12f)

        val shoulderY = 64f + bob + 0.8f * sin(time * 2.4f)
        if (st == "attack") {
            val q = 1f - pl.attackTimer / 0.28f
            armA = -115f + q * 150f
            elbowA = 20f
        }
        drawArm(base, r, -11f, shoulderY, armB, elbowB, alpha, false)
        val shieldHand = handPos(2f, shoulderY, -11f, armB, elbowB)
        val rim = trs(shieldHand[0], shieldHand[1], shieldHand[2] - 3f, 0f, 0f, 90f, 16.5f, 3.5f, 16.5f)
        r.draw(r.cylMesh, mul(base, rim), BROWN, alpha)
        val shield = trs(shieldHand[0], shieldHand[1], shieldHand[2] - 1.5f, 0f, 0f, 90f, 14.5f, 3f, 14.5f)
        r.draw(r.cylMesh, mul(base, shield), GOLD, alpha)
        sphereAt(r, base, shieldHand[0], shieldHand[1], shieldHand[2] + 0.5f, 3.5f, 3.5f, 3.5f, WHITE, alpha)

        drawArm(base, r, 11f, shoulderY, armA, elbowA, alpha, true)
        val hand = handPos(2f, shoulderY, 11f, armA, elbowA)
        val swingAng = armA + elbowA
        val bladeCx = hand[0] + sinD(swingAng) * 14f
        val bladeCy = hand[1] - cosD(swingAng) * 14f
        val guard = trs(hand[0], hand[1], hand[2], swingAng, 0f, 0f, 8f, 3f, 4f)
        r.draw(r.boxMesh, mul(base, guard), GOLD_DARK, alpha)
        val blade = trs(bladeCx, bladeCy, hand[2], swingAng, 0f, 0f, 2.6f, 26f, 1.6f)
        r.draw(r.boxMesh, mul(base, blade), BLADE, alpha)
        val pommel = trs(hand[0] - sinD(swingAng) * 4f, hand[1] + cosD(swingAng) * 4f, hand[2], swingAng, 0f, 0f, 3f, 3f, 3f)
        r.draw(r.sphMesh, mul(base, pommel), GOLD_DARK, alpha)

        if (st == "attack") {
            val q = 1f - pl.attackTimer / 0.28f
            val slash = trs(2f, shoulderY, 16f, armA + elbowA - 90f, 0f, 0f, 1f, 1f, 1f)
            r.draw(r.arcMesh, mul(base, slash), WHITE, (1f - q) * 0.55f, unlit = true)
        }
    }

    private fun handPos(sx: Float, sy: Float, sz: Float, armAng: Float, elbow: Float): FloatArray {
        val ex = sx + 2f + sinD(armAng) * 13f
        val ey = sy - cosD(armAng) * 13f
        val hx = ex + sinD(armAng + elbow) * 12f
        val hy = ey - cosD(armAng + elbow) * 12f
        return floatArrayOf(hx, hy, sz)
    }

    private fun drawArm(base: FloatArray, r: GLRenderer, z: Float, shoulderY: Float, armAng: Float, elbow: Float, alpha: Float, near: Boolean) {
        val sx = 2f
        val ex = sx + sinD(armAng) * 13f
        val ey = shoulderY - cosD(armAng) * 13f
        val hx = ex + sinD(armAng + elbow) * 12f
        val hy = ey - cosD(armAng + elbow) * 12f
        limb(r, base, sx, shoulderY, z, ex, ey, z, 4.2f, VEST, alpha)
        limb(r, base, ex, ey, z, hx, hy, z, 3.6f, SKIN, alpha)
        sphereAt(r, base, hx, hy, z, 3.8f, 3.8f, 3.8f, SKIN, alpha)
    }

    private fun leg(base: FloatArray, r: GLRenderer, z: Float, hipDeg: Float, kneeDeg: Float, bob: Float, alpha: Float) {
        val kx = sinD(hipDeg) * 16f
        val ky = 42f + bob - cosD(hipDeg) * 16f
        val shinAng = hipDeg - kneeDeg
        val ax2 = kx + sinD(shinAng) * 14f
        val ay2 = ky - cosD(shinAng) * 14f
        limb(r, base, 0f, 42f + bob, z, kx, ky, z, 5.5f, PANTS, alpha)
        limb(r, base, kx, ky, z, ax2, ay2, z, 4.5f, PANTS, alpha)
        boxAt(r, base, ax2 + 2.5f, ay2 - 3.5f, z, 15f, 7f, 11f, BOOTS, alpha)
    }

    fun drawDiv(r: GLRenderer, e: Enemy, camX: Float, time: Float) {
        if (e.x + e.w < camX - 200f || e.x > camX + 1480f) return
        val base = trs(e.x + e.w / 2f - camX, 720f - (e.y + e.h), 0f, 0f, if (e.facing < 0) 180f else 0f, 0f, 1f, 1f, 1f)
        val t = e.animTime
        val bob = 3f * abs(sin(t * 8f))
        val s = sin(t * 8f)

        limb(r, base, -10f, 36f, 0f, -10f + 5f * s, 4f, 0f, 6f, DIV_BELLY, 1f)
        limb(r, base, 10f, 36f, 0f, 10f - 5f * s, 4f, 0f, 6f, DIV_BELLY, 1f)
        boxAt(r, base, -10f + 5f * s, 3f, 0f, 14f, 7f, 12f, DIV_HORN, 1f)
        boxAt(r, base, 10f - 5f * s, 3f, 0f, 14f, 7f, 12f, DIV_HORN, 1f)

        sphereAt(r, base, 0f, 58f + bob, 0f, 34f, 31f, 27f, DIV_BODY, 1f)
        sphereAt(r, base, 6f, 50f + bob, 7f, 21f, 19f, 16f, DIV_BELLY, 1f)

        limb(r, base, -22f, 66f + bob, 0f, -27f, 42f + bob, 4f, 6f, DIV_BODY, 1f)
        limb(r, base, 22f, 66f + bob, 0f, 27f + 6f * s, 42f + bob, -4f, 6f, DIV_BODY, 1f)

        val hornL = trs(-14f, 86f + bob, 0f, -14f, 0f, 0f, 6.5f, 18f, 6.5f)
        r.draw(r.coneMesh, mul(base, hornL), DIV_HORN, 1f)
        val hornR = trs(14f, 86f + bob, 0f, 14f, 0f, 0f, 6.5f, 18f, 6.5f)
        r.draw(r.coneMesh, mul(base, hornR), DIV_HORN, 1f)

        sphereAt(r, base, 27f, 63f + bob, 10f, 4.6f, 4.6f, 4.6f, RED_EYE, 1f)
        sphereAt(r, base, 27f, 63f + bob, -10f, 4.6f, 4.6f, 4.6f, RED_EYE, 1f)
        sphereAt(r, base, 30f, 63f + bob, 10f, 1.9f, 1.9f, 1.9f, DARK, 1f)
        sphereAt(r, base, 30f, 63f + bob, -10f, 1.9f, 1.9f, 1.9f, DARK, 1f)
        boxAt(r, base, 29f, 50f + bob, 0f, 5f, 3.5f, 13f, DIV_HORN, 1f)
    }

    fun drawFlyer(r: GLRenderer, e: Enemy, camX: Float, time: Float) {
        if (e.x + e.w < camX - 200f || e.x > camX + 1480f) return
        val base = trs(e.x + e.w / 2f - camX, 720f - (e.y + e.h / 2f), 0f, 0f, if (e.facing < 0) 180f else 0f, 0f, 1f, 1f, 1f)
        val t = e.animTime
        val flap = 34f * sin(t * 10f)

        val wingL = trs(0f, 4f, 8f, 0f, 0f, flap, 17f, 2f, 26f)
        r.draw(r.boxMesh, mul(base, wingL), PURPLE_DARK, 1f)
        val wingR = trs(0f, 4f, -8f, 0f, 0f, -flap, 17f, 2f, 26f)
        r.draw(r.boxMesh, mul(base, wingR), PURPLE_DARK, 1f)

        sphereAt(r, base, 0f, 0f, 0f, 21f, 16f, 17f, PURPLE, 1f)
        sphereAt(r, base, 3f, -4f, 2f, 13f, 9f, 11f, TEAL_LIGHT, 1f)

        val beak = trs(18f, 1f, 0f, -90f, 0f, 0f, 4.5f, 9f, 4.5f)
        r.draw(r.coneMesh, mul(base, beak), GOLD, 1f)
        val tail = trs(-19f, 2f, 0f, 90f, 0f, 0f, 5.5f, 13f, 5.5f)
        r.draw(r.coneMesh, mul(base, tail), PURPLE_DARK, 1f)

        sphereAt(r, base, 12f, 4f, 7f, 3.6f, 3.6f, 3.6f, YELLOW, 1f)
        sphereAt(r, base, 12f, 4f, -7f, 3.6f, 3.6f, 3.6f, YELLOW, 1f)
        sphereAt(r, base, 14.5f, 4f, 7f, 1.5f, 1.5f, 1.5f, DARK, 1f)
        sphereAt(r, base, 14.5f, 4f, -7f, 1.5f, 1.5f, 1.5f, DARK, 1f)
    }

    fun drawCollectible(r: GLRenderer, col: Collectible, camX: Float, time: Float) {
        if (!col.alive) return
        if (col.x < camX - 100f || col.x > camX + 1380f) return
        val bob = 4f * sin(time * 3f + col.x * 0.05f)
        val ty = 720f - (col.y + bob)
        if (col.type == 0) {
            val spin = time * 140f + col.x
            val disc = trs(col.x - camX, ty, 0f, 0f, spin, 90f, 17f, 4f, 17f)
            r.draw(r.cylMesh, disc, GOLD, 1f)
            val inner = trs(col.x - camX, ty, 0f, 0f, spin, 90f, 12f, 5.5f, 12f)
            r.draw(r.cylMesh, inner, GOLD_DARK, 1f)
        } else {
            val m = trs(col.x - camX, ty, 0f, 0f, time * 90f + col.x, 0f, 20f, 26f, 20f)
            r.draw(r.octaMesh, m, TEAL, 1f)
            val m2 = trs(col.x - camX, ty, 0f, 0f, time * 90f + col.x + 45f, 0f, 12f, 16f, 12f)
            r.draw(r.octaMesh, m2, TEAL_LIGHT, 0.85f)
        }
    }

    fun drawCheckpoint(r: GLRenderer, cp: Checkpoint, camX: Float, time: Float) {
        if (cp.x < camX - 150f || cp.x > camX + 1430f) return
        val glY = 720f - cp.groundY
        val baseBox = trs(cp.x - camX, glY + 5f, -20f, 0f, 0f, 0f, 16f, 10f, 16f)
        r.draw(r.boxMesh, baseBox, STONE, 1f)
        val pole = trs(cp.x - camX, glY + 10f, -20f, 0f, 0f, 0f, 3f, 110f, 3f)
        r.draw(r.cylMesh, pole, BROWN, 1f)
        val color = if (cp.activated) GOLD else floatArrayOf(0.62f, 0.62f, 0.62f)
        val wave = 6f * sin(time * 4f)
        val flag = trs(cp.x + 26f - camX, glY + 96f + wave * 0.3f, -20f, wave, 0f, 0f, 44f, 26f, 2f)
        r.draw(r.boxMesh, flag, color, 1f)
    }

    private fun null2Base(): FloatArray = newMat()

    fun drawGoal(r: GLRenderer, level: LevelManager, camX: Float, time: Float) {
        val goal = level.goal
        if (goal.right < camX - 200f || goal.left > camX + 1480f) return
        val cx = (goal.left + goal.right) / 2f - camX
        val topY = 720f - goal.top
        val botY = 720f - goal.bottom
        val midY = (topY + botY) / 2f
        val h = topY - botY

        boxAt(r, null2Base(), goal.left - 10f - camX, midY, -35f, 20f, h + 40f, 60f, SAND_TOP, 1f)
        boxAt(r, null2Base(), goal.right + 10f - camX, midY, -35f, 20f, h + 40f, 60f, SAND_TOP, 1f)
        boxAt(r, null2Base(), cx, topY + 22f, -35f, 130f, 24f, 60f, SAND_TOP, 1f)
        boxAt(r, null2Base(), cx, topY + 8f, -36f, 130f, 8f, 62f, TURQUOISE, 1f)
        boxAt(r, null2Base(), cx, midY, -38f, 100f, h, 8f, INDIGO, 1f)
        boxAt(r, null2Base(), cx, midY, -35f, 84f, h - 16f, 4f, GOLD, 0.25f + 0.12f * sin(time * 3f))
    }

    fun drawShadow(r: GLRenderer, x: Float, groundY: Float, sizeX: Float, sizeZ: Float, alpha: Float, camX: Float) {
        if (x < camX - 150f || x > camX + 1430f) return
        val m = trs(x - camX, 720f - groundY + 1f, -18f, 0f, 0f, 0f, sizeX, 1f, sizeZ)
        r.draw(r.discMesh, m, floatArrayOf(0.05f, 0.05f, 0.05f), alpha, unlit = true)
    }

    fun drawWater(r: GLRenderer, level: LevelManager, camX: Float, time: Float) {
        for (pit in level.pits) {
            if (pit.right < camX - 100f || pit.left > camX + 1380f) continue
            val cx = (pit.left + pit.right) / 2f - camX
            val h = pit.bottom - pit.top
            val cy = 720f - (pit.top + h / 2f)
            val m = trs(cx, cy, -78f, 0f, 0f, 0f, pit.width(), h, 120f)
            r.draw(r.boxMesh, m, WATER, 0.82f)
            for (i in 0..3) {
                val wy = 720f - (pit.top + 14f + i * 26f)
                val wo = 8f * sin(time * 2f + i)
                val wv = trs(cx + wo, wy, -17f, 0f, 0f, 0f, pit.width() - 40f, 5f, 100f)
                r.draw(r.boxMesh, wv, WHITE, 0.28f)
            }
        }
    }

    fun trsPublic(tx: Float, ty: Float, tz: Float, rz: Float, ry: Float, rx: Float, sx: Float, sy: Float, sz: Float): FloatArray =
        trs(tx, ty, tz, rz, ry, rx, sx, sy, sz)

    fun drawShadowFor(r: GLRenderer, game: GameManager, camX: Float) {
        val pl = game.player
        val air = (pl.lastGroundY - (pl.y + pl.h)).coerceAtLeast(0f)
        val shrink = 1f - (air / 300f).coerceAtMost(0.5f)
        drawShadow(r, pl.x + pl.w / 2f, pl.lastGroundY, 30f * shrink, 16f * shrink, 0.22f, camX)
        for (e in game.level.enemies) {
            if (!e.alive || e.type != 0) continue
            drawShadow(r, e.x + e.w / 2f, e.y + e.h, 26f, 14f, 0.20f, camX)
        }
    }
}
