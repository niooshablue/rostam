package com.niooshablue.rostam

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin

object Sprites {
    lateinit var rostamIdle: List<Bitmap>
    lateinit var rostamRun: List<Bitmap>
    lateinit var rostamJump: Bitmap
    lateinit var rostamFall: Bitmap
    lateinit var rostamAttack: List<Bitmap>
    lateinit var rostamHurt: Bitmap
    lateinit var rostamCheer: List<Bitmap>
    lateinit var divFrames: List<Bitmap>
    lateinit var flyerFrames: List<Bitmap>
    lateinit var coinFrames: List<Bitmap>
    lateinit var jewelTex: Bitmap
    lateinit var brickTex: Bitmap
    lateinit var grassTex: Bitmap
    lateinit var waterTex: Bitmap
    lateinit var flagOffTex: Bitmap
    lateinit var flagOnTex: Bitmap
    lateinit var goalTex: Bitmap

    private val OUT = 0xFF26201B.toInt()
    private val ARMOR = 0xFF2C5FA8.toInt()
    private val ARMOR_D = 0xFF1E4078.toInt()
    private val ARMOR_L = 0xFF4A86D0.toInt()
    private val GOLDC = 0xFFF2B632.toInt()
    private val GOLD_D = 0xFFC08A18.toInt()
    private val GOLD_L = 0xFFFFDF80.toInt()
    private val CAPE = 0xFFC62828.toInt()
    private val CAPE_D = 0xFF8E1B1B.toInt()
    private val SKIN = 0xFFF0C090.toInt()
    private val SKIN_D = 0xFFD9A668.toInt()
    private val STEEL = 0xFFB8C4D0.toInt()
    private val STEEL_D = 0xFF8494A4.toInt()
    private val PLUME = 0xFFF7F7F7.toInt()
    private val BROWN = 0xFF6B4226.toInt()
    private val BLADE = 0xFFDDE6EC.toInt()
    private val BLADE_D = 0xFF9FB2C0.toInt()

    private fun darken(col: Int, f: Float): Int {
        val r = ((col shr 16) and 0xFF) * f
        val g = ((col shr 8) and 0xFF) * f
        val b = (col and 0xFF) * f
        return Color.rgb(r.toInt(), g.toInt(), b.toInt())
    }

    private fun sinD(deg: Float): Float = sin(Math.toRadians(deg.toDouble())).toFloat()
    private fun cosD(deg: Float): Float = cos(Math.toRadians(deg.toDouble())).toFloat()

    private fun limb(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, col: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = w + 5f
        p.color = OUT
        c.drawLine(x1, y1, x2, y2, p)
        p.strokeWidth = w
        p.color = col
        c.drawLine(x1, y1, x2, y2, p)
        p.strokeWidth = w * 0.3f
        p.color = Color.argb(60, 255, 255, 255)
        c.drawLine(x1 - w * 0.12f, y1 - w * 0.15f, x2 - w * 0.12f, y2 - w * 0.15f, p)
    }

    private fun blob(c: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, base: Int, hi: Int, outline: Boolean = true) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(cx - rx * 0.3f, cy - ry * 0.4f, Math.max(rx, ry) * 1.5f, intArrayOf(hi, base), null, Shader.TileMode.CLAMP)
        c.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), p)
        p.shader = null
        if (outline) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f
            p.color = OUT
            c.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), p)
        }
    }

    private fun shape(c: Canvas, path: Path, base: Int, hi: Int, vertical: Boolean = true) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val b = RectF()
        path.computeBounds(b, true)
        p.shader = if (vertical) {
            LinearGradient(0f, b.top, 0f, b.bottom, hi, base, Shader.TileMode.CLAMP)
        } else {
            LinearGradient(b.left, 0f, b.right, 0f, hi, base, Shader.TileMode.CLAMP)
        }
        c.drawPath(path, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = OUT
        c.drawPath(path, p)
    }

    private class Pose(
        val hipA: Float = 2f,
        val kneeA: Float = 8f,
        val hipB: Float = -2f,
        val kneeB: Float = 8f,
        val armA: Float = 10f,
        val elbowA: Float = 30f,
        val armB: Float = -10f,
        val elbowB: Float = 25f,
        val lean: Float = 0f,
        val bob: Float = 0f,
        val breathe: Float = 1f,
        val attackQ: Float = -1f,
        val capeFlap: Float = 0f,
        val face: Int = 0
    )

    private fun paintRostam(pose: Pose): Bitmap {
        val W = 120
        val H = 192
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = 60f
        val fy = 188f
        val u = 2f

        val hipY = fy - 42f * u + pose.bob * u * 0.4f
        val shY = fy - 64f * u + pose.bob * u
        val torCx = cx + pose.lean * 0.25f
        val torCy = fy - 52f * u + pose.bob * u
        val headCx = torCx + 3f + pose.lean * 0.35f
        val headCy = shY - 28f

        val cape = Path()
        val flap = pose.capeFlap * 12f
        cape.moveTo(torCx - 12f, shY - 8f)
        cape.quadTo(torCx - 40f - flap, shY + 22f, torCx - 34f - flap * 1.6f, shY + 58f + flap)
        cape.quadTo(torCx - 16f, shY + 44f, torCx + 6f, shY + 34f)
        cape.close()
        shape(c, cape, CAPE, CAPE_D)

        val faSx = torCx - 10f
        val faSy = shY + 4f
        val faEx = faSx + sinD(pose.armB) * 26f
        val faEy = faSy + cosD(pose.armB) * 26f
        val faHx = faEx + sinD(pose.armB + pose.elbowB) * 24f
        val faHy = faEy + cosD(pose.armB + pose.elbowB) * 24f
        limb(c, faSx, faSy, faEx, faEy, 11f, darken(ARMOR, 0.8f))
        limb(c, faEx, faEy, faHx, faHy, 9f, darken(SKIN, 0.85f))
        blob(c, faHx, faHy, 8f, 8f, darken(SKIN, 0.85f), SKIN)
        drawShield(c, faHx + 6f, faHy + 4f, 22f)

        drawLeg(c, cx - 7f, hipY, pose.hipB, pose.kneeB, true)
        drawLeg(c, cx + 5f, hipY, pose.hipA, pose.kneeA, false)

        val tor = RectF(torCx - 23f, torCy - 30f * pose.breathe, torCx + 23f, torCy + 30f * pose.breathe)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG)
        tp.shader = LinearGradient(0f, tor.top, 0f, tor.bottom, ARMOR_L, ARMOR_D, Shader.TileMode.CLAMP)
        c.drawRoundRect(tor, 14f, 14f, tp)
        tp.shader = null
        tp.style = Paint.Style.STROKE
        tp.strokeWidth = 4f
        tp.color = OUT
        c.drawRoundRect(tor, 14f, 14f, tp)
        tp.style = Paint.Style.STROKE
        tp.strokeWidth = 3f
        tp.color = GOLDC
        c.drawLine(torCx - 14f, torCy - 14f, torCx + 14f, torCy - 14f, tp)
        c.drawLine(torCx + 14f, torCy - 14f, torCx + 14f, torCy + 6f, tp)
        c.drawLine(torCx - 14f, torCy - 14f, torCx - 14f, torCy + 6f, tp)
        tp.style = Paint.Style.FILL
        val belt = RectF(torCx - 24f, torCy + 16f, torCx + 24f, torCy + 25f)
        tp.shader = LinearGradient(0f, belt.top, 0f, belt.bottom, GOLDC, GOLD_D, Shader.TileMode.CLAMP)
        c.drawRoundRect(belt, 4f, 4f, tp)
        tp.shader = null
        tp.style = Paint.Style.STROKE
        tp.strokeWidth = 3f
        tp.color = OUT
        c.drawRoundRect(belt, 4f, 4f, tp)
        blob(c, torCx, torCy - 2f, 7f, 9f, GOLDC, GOLD_L)
        blob(c, torCx - 21f, shY + 2f, 12f, 10f, GOLDC, GOLD_L)
        blob(c, torCx + 21f, shY + 2f, 12f, 10f, GOLDC, GOLD_L)

        val naSx = torCx + 12f
        val naSy = shY + 4f
        val naEx = naSx + sinD(pose.armA) * 26f
        val naEy = naSy + cosD(pose.armA) * 26f
        val naHx = naEx + sinD(pose.armA + pose.elbowA) * 24f
        val naHy = naEy + cosD(pose.armA + pose.elbowA) * 24f
        limb(c, naSx, naSy, naEx, naEy, 12f, ARMOR)
        limb(c, naEx, naEy, naHx, naHy, 10f, SKIN)
        blob(c, naHx, naHy, 8f, 8f, SKIN, SKIN_D)
        if (pose.attackQ >= 0f) {
            drawSword(c, naHx, naHy, pose.armA + pose.elbowA - 90f, 1f)
            drawSlash(c, naSx, naSy, 90f - (pose.armA + pose.elbowA), (1f - pose.attackQ) * 0.55f)
        } else if (pose.face == 2) {
            drawSword(c, naHx, naHy, pose.armA + pose.elbowA - 90f, 1f)
        } else {
            drawSword(c, naHx, naHy, pose.armA + pose.elbowA - 150f, 1f)
        }

        blob(c, headCx, headCy, 20f, 20f, SKIN, SKIN_D)
        val beard = Path()
        beard.moveTo(headCx - 14f, headCy + 6f)
        beard.quadTo(headCx - 2f, headCy + 34f, headCx + 14f, headCy + 8f)
        beard.quadTo(headCx + 2f, headCy + 16f, headCx - 14f, headCy + 6f)
        beard.close()
        shape(c, beard, 0xFF4A3626.toInt(), 0xFF33241A.toInt())
        val eyeX = headCx + 9f
        if (pose.face == 1) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f
            p.color = OUT
            c.drawLine(eyeX - 6f, headCy - 4f, eyeX + 6f, headCy - 2f, p)
            val mouth = RectF(headCx + 4f, headCy + 8f, headCx + 16f, headCy + 16f)
            p.style = Paint.Style.FILL
            p.color = 0xFF7A2A22.toInt()
            c.drawOval(mouth, p)
        } else {
            blob(c, eyeX, headCy - 3f, 6.5f, 7.5f, Color.WHITE, 0xFFF0F0F0.toInt(), outline = false)
            blob(c, eyeX + 2f, headCy - 3f, 3f, 3.5f, 0xFF1A1A1A.toInt(), 0xFF1A1A1A.toInt(), outline = false)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4.5f
            p.color = OUT
            c.drawLine(eyeX - 7f, headCy - 13f, eyeX + 7f, headCy - 10f, p)
            if (pose.face == 2) {
                p.strokeWidth = 4f
                c.drawArc(RectF(headCx + 2f, headCy - 2f, headCx + 18f, headCy + 12f), 20f, 140f, false, p)
            }
        }

        val helm = Path()
        helm.moveTo(headCx - 22f, headCy - 2f)
        helm.quadTo(headCx - 22f, headCy - 30f, headCx + 2f, headCy - 30f)
        helm.quadTo(headCx + 24f, headCy - 30f, headCx + 24f, headCy - 2f)
        helm.close()
        shape(c, helm, STEEL, STEEL_D)
        val band = RectF(headCx - 23f, headCy - 8f, headCx + 25f, headCy - 1f)
        val bp = Paint(Paint.ANTI_ALIAS_FLAG)
        bp.shader = LinearGradient(0f, band.top, 0f, band.bottom, GOLD_L, GOLD_D, Shader.TileMode.CLAMP)
        c.drawRoundRect(band, 3f, 3f, bp)
        val plume = Path()
        val pw = pose.capeFlap * 4f
        plume.moveTo(headCx - 4f, headCy - 28f)
        plume.quadTo(headCx - 30f + pw, headCy - 44f, headCx - 46f - pw, headCy - 24f)
        plume.quadTo(headCx - 26f + pw, headCy - 30f, headCx - 8f, headCy - 24f)
        plume.close()
        shape(c, plume, PLUME, 0xFFD8DDE2.toInt())
        blob(c, headCx + 1f, headCy - 31f, 5f, 5f, GOLDC, GOLD_L)
        if (pose.face == 1) {
            c.save()
            c.rotate(8f, headCx, headCy)
            c.restore()
        }
        return bmp
    }

    private fun drawLeg(c: Canvas, hipX: Float, hipY: Float, hipDeg: Float, kneeDeg: Float, far: Boolean) {
        val thighL = 32f
        val shinL = 28f
        val kx = hipX + sinD(hipDeg) * thighL
        val ky = hipY + cosD(hipDeg) * thighL
        val sa = hipDeg - kneeDeg
        val ax = kx + sinD(sa) * shinL
        val ay = ky + cosD(sa) * shinL
        val pants = if (far) darken(0xFF274472.toInt(), 0.8f) else 0xFF274472.toInt()
        limb(c, hipX, hipY, kx, ky, 12f, pants)
        limb(c, kx, ky, ax, ay, 10f, pants)
        val bootCol = if (far) darken(BROWN, 0.8f) else BROWN
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, ay - 8f, 0f, ay + 10f, bootCol, darken(bootCol, 0.7f), Shader.TileMode.CLAMP)
        val boot = RectF(ax - 13f, ay - 8f, ax + 17f, ay + 10f)
        c.drawRoundRect(boot, 6f, 6f, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = OUT
        c.drawRoundRect(boot, 6f, 6f, p)
        p.style = Paint.Style.FILL
        p.color = GOLDC
        c.drawRect(ax - 13f, ay - 8f, ax + 17f, ay - 5f, p)
    }

    private fun drawShield(c: Canvas, cx: Float, cy: Float, r: Float) {
        blob(c, cx, cy, r, r, 0xFF2C5FA8.toInt(), 0xFF4A86D0.toInt())
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 7f
        p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, GOLD_L, GOLD_D, Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r - 3f, p)
        p.shader = null
        p.style = Paint.Style.FILL
        p.color = GOLDC
        val mane = Path()
        val mr = r * 0.52f
        for (i in 0 until 8) {
            val a0 = Math.toRadians((i * 45 - 90).toDouble())
            val a1 = Math.toRadians((i * 45 - 55).toDouble())
            mane.moveTo(cx + (mr * 0.75f * Math.cos(a0)).toFloat(), cy + (mr * 0.75f * Math.sin(a0)).toFloat())
            mane.lineTo(cx + (mr * 1.25f * Math.cos((a0 + a1) / 2)).toFloat(), cy + (mr * 1.25f * Math.sin((a0 + a1) / 2)).toFloat())
            mane.lineTo(cx + (mr * 0.75f * Math.cos(a1)).toFloat(), cy + (mr * 0.75f * Math.sin(a1)).toFloat())
            mane.close()
        }
        c.drawPath(mane, p)
        blob(c, cx, cy, mr * 0.72f, mr * 0.72f, GOLDC, GOLD_L)
        p.color = 0xFF6B4A10.toInt()
        c.drawCircle(cx - mr * 0.25f, cy - mr * 0.1f, 2.4f, p)
        c.drawCircle(cx + mr * 0.25f, cy - mr * 0.1f, 2.4f, p)
        p.strokeWidth = 2.5f
        p.style = Paint.Style.STROKE
        c.drawLine(cx - mr * 0.3f, cy + mr * 0.3f, cx + mr * 0.3f, cy + mr * 0.3f, p)
    }

    private fun drawSword(c: Canvas, hx: Float, hy: Float, angleDeg: Float, alpha: Float) {
        c.save()
        c.translate(hx, hy)
        c.rotate(angleDeg)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.alpha = (alpha * 255).toInt()
        val blade = RectF(-4f, -58f, 4f, -6f)
        p.shader = LinearGradient(-4f, 0f, 4f, 0f, BLADE, BLADE_D, Shader.TileMode.CLAMP)
        c.drawRoundRect(blade, 3f, 3f, p)
        p.shader = null
        p.color = 0xFF6E8494.toInt()
        c.drawRect(-1.2f, -54f, 1.2f, -10f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = OUT
        c.drawRoundRect(blade, 3f, 3f, p)
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, -8f, 0f, -2f, GOLD_L, GOLD_D, Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(-12f, -9f, 12f, -3f), 2f, 2f, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = OUT
        c.drawRoundRect(RectF(-12f, -9f, 12f, -3f), 2f, 2f, p)
        p.style = Paint.Style.FILL
        p.color = BROWN
        c.drawRoundRect(RectF(-3.5f, -2f, 3.5f, 14f), 3f, 3f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = OUT
        c.drawRoundRect(RectF(-3.5f, -2f, 3.5f, 14f), 3f, 3f, p)
        p.style = Paint.Style.FILL
        p.color = GOLDC
        c.drawCircle(0f, 17f, 4.5f, p)
        c.restore()
    }

    private fun drawSlash(c: Canvas, sx: Float, sy: Float, centerDeg: Float, alpha: Float) {
        if (alpha <= 0.02f) return
        val outer = RectF(sx - 64f, sy - 64f, sx + 64f, sy + 64f)
        val inner = RectF(sx - 42f, sy - 42f, sx + 42f, sy + 42f)
        val start = centerDeg - 38f
        val sweep = 76f
        val path = Path()
        path.arcTo(outer, start, sweep)
        path.arcTo(inner, start + sweep, -sweep)
        path.close()
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.argb((alpha * 255).toInt(), 255, 255, 255)
        c.drawPath(path, p)
    }

    private fun paintDiv(frame: Int): Bitmap {
        val W = 144
        val H = 168
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = 72f
        val fy = 164f
        val tilt = if (frame == 0) -3f else 3f
        c.save()
        c.rotate(tilt, cx, fy - 60f)
        val swing = if (frame == 0) 10f else -10f
        limb(c, cx - 18f, fy - 52f, cx - 22f + swing, fy - 6f, 16f, 0xFFD7DCE2.toInt())
        limb(c, cx + 18f, fy - 52f, cx + 22f - swing, fy - 6f, 16f, 0xFFD7DCE2.toInt())
        blob(c, cx - 22f + swing, fy - 4f, 15f, 8f, 0xFFB9C2CC.toInt(), 0xFFD7DCE2.toInt())
        blob(c, cx + 22f - swing, fy - 4f, 15f, 8f, 0xFFB9C2CC.toInt(), 0xFFD7DCE2.toInt())
        limb(c, cx - 48f, fy - 108f, cx - 60f - swing * 0.6f, fy - 58f, 13f, 0xFFE8ECF1.toInt())
        limb(c, cx + 48f, fy - 108f, cx + 60f + swing * 0.6f, fy - 58f, 13f, 0xFFE8ECF1.toInt())
        for (i in -1..1) {
            val claw = Path()
            val hx = cx + i * 10f + 52f + swing * 0.6f
            claw.moveTo(hx, fy - 56f)
            claw.lineTo(hx + 6f, fy - 40f)
            claw.lineTo(hx + 12f, fy - 56f)
            claw.close()
            shape(c, claw, 0xFFF2F4F6.toInt(), 0xFFD7DCE2.toInt())
        }
        blob(c, cx, fy - 76f, 58f, 56f, 0xFFDDE2E8.toInt(), 0xFFF6F8FA.toInt())
        blob(c, cx + 10f, fy - 56f, 34f, 26f, 0xFFC7CFD8.toInt(), 0xFFE4E9EE.toInt())
        for (i in 0 until 6) {
            val a = Math.PI * (i + 0.5) / 6.0
            val tx = cx + (58f * Math.cos(a + Math.PI)).toFloat()
            val ty = fy - 76f + (56f * Math.sin(a + Math.PI)).toFloat()
            val tuft = Path()
            tuft.moveTo(tx - 7f, ty + 4f)
            tuft.lineTo(tx, ty - 12f)
            tuft.lineTo(tx + 7f, ty + 4f)
            tuft.close()
            shape(c, tuft, 0xFFE8ECF1.toInt(), 0xFFD7DCE2.toInt())
        }
        val cloth = RectF(cx - 26f, fy - 34f, cx + 26f, fy - 12f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, cloth.top, 0f, cloth.bottom, 0xFF8B5A2B.toInt(), 0xFF6B4226.toInt(), Shader.TileMode.CLAMP)
        c.drawRoundRect(cloth, 6f, 6f, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = OUT
        c.drawRoundRect(cloth, 6f, 6f, p)
        val hornL = Path()
        hornL.moveTo(cx - 30f, fy - 122f)
        hornL.quadTo(cx - 52f, fy - 148f, cx - 44f, fy - 164f)
        hornL.quadTo(cx - 30f, fy - 146f, cx - 18f, fy - 124f)
        hornL.close()
        shape(c, hornL, 0xFFB0BAC4.toInt(), 0xFF8B96A2.toInt())
        val hornR = Path()
        hornR.moveTo(cx + 30f, fy - 122f)
        hornR.quadTo(cx + 52f, fy - 148f, cx + 44f, fy - 164f)
        hornR.quadTo(cx + 30f, fy - 146f, cx + 18f, fy - 124f)
        hornR.close()
        shape(c, hornR, 0xFFB0BAC4.toInt(), 0xFF8B96A2.toInt())
        blob(c, cx - 16f, fy - 96f, 11f, 12f, 0xFFE53935.toInt(), 0xFFFF6F60.toInt())
        blob(c, cx + 16f, fy - 96f, 11f, 12f, 0xFFE53935.toInt(), 0xFFFF6F60.toInt())
        blob(c, cx - 13f, fy - 96f, 4.5f, 5f, 0xFF1A1A1A.toInt(), 0xFF1A1A1A.toInt(), outline = false)
        blob(c, cx + 19f, fy - 96f, 4.5f, 5f, 0xFF1A1A1A.toInt(), 0xFF1A1A1A.toInt(), outline = false)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 6f
        p.color = OUT
        c.drawLine(cx - 28f, fy - 114f, cx - 6f, fy - 106f, p)
        c.drawLine(cx + 28f, fy - 114f, cx + 6f, fy - 106f, p)
        val mouth = Path()
        mouth.moveTo(cx - 22f, fy - 74f)
        mouth.quadTo(cx, fy - 58f, cx + 22f, fy - 74f)
        mouth.quadTo(cx, fy - 66f, cx - 22f, fy - 74f)
        mouth.close()
        shape(c, mouth, 0xFF5E2A24.toInt(), 0xFF7A3830.toInt())
        p.style = Paint.Style.FILL
        p.color = Color.WHITE
        val fang1 = Path()
        fang1.moveTo(cx - 12f, fy - 68f)
        fang1.lineTo(cx - 8f, fy - 58f)
        fang1.lineTo(cx - 4f, fy - 68f)
        fang1.close()
        c.drawPath(fang1, p)
        val fang2 = Path()
        fang2.moveTo(cx + 4f, fy - 68f)
        fang2.lineTo(cx + 8f, fy - 58f)
        fang2.lineTo(cx + 12f, fy - 68f)
        fang2.close()
        c.drawPath(fang2, p)
        c.restore()
        return bmp
    }

    private fun paintFlyer(frame: Int): Bitmap {
        val W = 128
        val H = 112
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = 64f
        val cy = 58f
        val wingY = if (frame == 0) -34f else 6f
        for (side in intArrayOf(-1, 1)) {
            val wing = Path()
            wing.moveTo(cx + side * 10f, cy - 4f)
            wing.quadTo(cx + side * 44f, cy + wingY, cx + side * 62f, cy + wingY * 0.4f + 8f)
            wing.quadTo(cx + side * 40f, cy + 14f, cx + side * 10f, cy + 10f)
            wing.close()
            shape(c, wing, 0xFF5E44A8.toInt(), 0xFF7E5FC8.toInt())
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = 0xFF3E2E78.toInt()
            for (k in 1..2) {
                c.drawLine(cx + side * 14f, cy, cx + side * (30f + k * 14f), cy + wingY * (0.3f + k * 0.25f), p)
            }
        }
        blob(c, cx, cy, 26f, 21f, 0xFF8E6FD0.toInt(), 0xFFA98FE0.toInt())
        blob(c, cx + 4f, cy + 6f, 16f, 12f, 0xFF6ED0C8.toInt(), 0xFF9FE8E2.toInt())
        val earL = Path()
        earL.moveTo(cx - 12f, cy - 16f)
        earL.lineTo(cx - 16f, cy - 32f)
        earL.lineTo(cx - 2f, cy - 20f)
        earL.close()
        shape(c, earL, 0xFF7E5FC8.toInt(), 0xFF5E44A8.toInt())
        val earR = Path()
        earR.moveTo(cx + 12f, cy - 16f)
        earR.lineTo(cx + 16f, cy - 32f)
        earR.lineTo(cx + 2f, cy - 20f)
        earR.close()
        shape(c, earR, 0xFF7E5FC8.toInt(), 0xFF5E44A8.toInt())
        val beak = Path()
        beak.moveTo(cx + 20f, cy - 2f)
        beak.lineTo(cx + 38f, cy + 3f)
        beak.lineTo(cx + 20f, cy + 9f)
        beak.close()
        shape(c, beak, 0xFFF2B632.toInt(), 0xFFFFDF80.toInt())
        blob(c, cx + 10f, cy - 8f, 6f, 7f, 0xFFFFEB3B.toInt(), 0xFFFFF9C4.toInt())
        blob(c, cx - 4f, cy - 8f, 6f, 7f, 0xFFFFEB3B.toInt(), 0xFFFFF9C4.toInt())
        blob(c, cx + 12f, cy - 8f, 2.6f, 3f, 0xFF1A1A1A.toInt(), 0xFF1A1A1A.toInt(), outline = false)
        blob(c, cx - 2f, cy - 8f, 2.6f, 3f, 0xFF1A1A1A.toInt(), 0xFF1A1A1A.toInt(), outline = false)
        val p2 = Paint(Paint.ANTI_ALIAS_FLAG)
        p2.style = Paint.Style.STROKE
        p2.strokeWidth = 4f
        p2.color = OUT
        c.drawLine(cx + 2f, cy - 18f, cx + 16f, cy - 15f, p2)
        c.drawLine(cx - 12f, cy - 15f, cx - 1f, cy - 18f, p2)
        p2.style = Paint.Style.FILL
        p2.color = Color.WHITE
        val t1 = Path()
        t1.moveTo(cx + 18f, cy + 9f)
        t1.lineTo(cx + 22f, cy + 17f)
        t1.lineTo(cx + 26f, cy + 9f)
        t1.close()
        c.drawPath(t1, p2)
        val tail = Path()
        tail.moveTo(cx - 24f, cy + 2f)
        tail.quadTo(cx - 44f, cy + 10f, cx - 54f, cy + 2f)
        tail.quadTo(cx - 44f, cy + 16f, cx - 22f, cy + 12f)
        tail.close()
        shape(c, tail, 0xFF5E44A8.toInt(), 0xFF3E2E78.toInt())
        return bmp
    }

    private fun paintCoin(squeeze: Float): Bitmap {
        val S = 68
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = 34f
        val cy = 34f
        val rx = 26f * squeeze
        if (rx < 4f) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.shader = LinearGradient(cx - 3f, 0f, cx + 3f, 0f, GOLD_L, GOLD_D, Shader.TileMode.CLAMP)
            c.drawRoundRect(RectF(cx - 3.5f, cy - 26f, cx + 3.5f, cy + 26f), 3f, 3f, p)
            return bmp
        }
        blob(c, cx, cy, rx, 26f, GOLDC, GOLD_L)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = GOLD_D
        c.drawCircle(cx, cy, rx - 5f, p)
        p.style = Paint.Style.FILL
        p.color = GOLD_D
        if (rx > 12f) {
            c.save()
            c.translate(cx, cy)
            c.rotate(45f)
            c.drawRect(RectF(-7f * squeeze, -7f, 7f * squeeze, 7f), p)
            c.restore()
            c.drawRect(RectF(cx - 7f * squeeze, cy - 7f, cx + 7f * squeeze, cy + 7f), p)
        }
        return bmp
    }

    private fun paintJewel(): Bitmap {
        val W = 76
        val H = 88
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = 38f
        val top = 12f
        val bot = 78f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun poly(pts: Array<FloatArray>, col: Int) {
            val path = Path()
            path.moveTo(pts[0][0], pts[0][1])
            for (i in 1 until pts.size) path.lineTo(pts[i][0], pts[i][1])
            path.close()
            p.color = col
            c.drawPath(path, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = OUT
            c.drawPath(path, p)
            p.style = Paint.Style.FILL
        }
        poly(arrayOf(floatArrayOf(cx - 30f, top + 18f), floatArrayOf(cx - 16f, top), floatArrayOf(cx + 16f, top), floatArrayOf(cx + 30f, top + 18f)), 0xFF80E0D8.toInt())
        poly(arrayOf(floatArrayOf(cx - 30f, top + 18f), floatArrayOf(cx + 30f, top + 18f), floatArrayOf(cx, bot)), 0xFF26A69A.toInt())
        poly(arrayOf(floatArrayOf(cx - 16f, top), floatArrayOf(cx - 30f, top + 18f), floatArrayOf(cx, top + 30f)), 0xFFB2F0EA.toInt())
        poly(arrayOf(floatArrayOf(cx + 16f, top), floatArrayOf(cx, top + 30f), floatArrayOf(cx + 30f, top + 18f)), 0xFF4DC4B8.toInt())
        p.color = Color.argb(220, 255, 255, 255)
        val spark = Path()
        spark.moveTo(cx - 8f, top + 2f)
        spark.lineTo(cx - 5f, top + 10f)
        spark.lineTo(cx - 13f, top + 10f)
        spark.close()
        c.drawPath(spark, p)
        return bmp
    }

    private fun paintBrick(): Bitmap {
        val S = 64
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint()
        p.color = 0xFF8A6A4A.toInt()
        c.drawRect(0f, 0f, 64f, 64f, p)
        for (row in 0 until 4) {
            val y = row * 16f
            val offset = if (row % 2 == 0) 0f else -32f
            var x = offset
            var i = 0
            while (x < 64f) {
                val shade = if ((row + i) % 2 == 0) 0xFFD2A86C.toInt() else 0xFFC6975C.toInt()
                p.color = shade
                c.drawRect(x + 1.5f, y + 1.5f, Math.min(x + 62f, 64f), y + 14.5f, p)
                p.color = Color.argb(90, 255, 255, 255)
                c.drawRect(x + 1.5f, y + 1.5f, Math.min(x + 62f, 64f), y + 4f, p)
                p.color = Color.argb(70, 0, 0, 0)
                c.drawRect(x + 1.5f, y + 12f, Math.min(x + 62f, 64f), y + 14.5f, p)
                x += 64f
                i++
            }
        }
        return bmp
    }

    private fun paintGrass(): Bitmap {
        val W = 32
        val H = 16
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint()
        p.shader = LinearGradient(0f, 0f, 0f, 16f, 0xFF4CAF50.toInt(), 0xFF2E7D32.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, 32f, 16f, p)
        p.shader = null
        for (i in 0 until 8) {
            val x = i * 4f + 2f
            p.color = if (i % 2 == 0) 0xFF66BB6A.toInt() else 0xFF388E3C.toInt()
            val blade = Path()
            blade.moveTo(x, 16f)
            blade.lineTo(x + 2f, (if (i % 3 == 0) -2f else 2f))
            blade.lineTo(x + 4f, 16f)
            blade.close()
            c.drawPath(blade, p)
        }
        p.color = Color.argb(80, 255, 255, 255)
        c.drawRect(0f, 0f, 32f, 2.5f, p)
        return bmp
    }

    private fun paintWater(): Bitmap {
        val S = 64
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint()
        p.shader = LinearGradient(0f, 0f, 0f, 64f, 0xFF4FA8D8.toInt(), 0xFF1B5E8A.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, 64f, 64f, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = Color.argb(120, 255, 255, 255)
        for (row in 0 until 3) {
            val y = 10f + row * 22f
            val path = Path()
            path.moveTo(0f, y)
            var x = 0f
            while (x < 64f) {
                path.quadTo(x + 8f, y - 5f, x + 16f, y)
                x += 16f
            }
            c.drawPath(path, p)
        }
        return bmp
    }

    private fun paintFlag(active: Boolean): Bitmap {
        val W = 88
        val H = 56
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val path = Path()
        path.moveTo(2f, 2f)
        path.lineTo(84f, 16f)
        path.lineTo(2f, 30f)
        path.close()
        p.shader = if (active) {
            LinearGradient(0f, 0f, 0f, 30f, GOLDC, GOLD_D, Shader.TileMode.CLAMP)
        } else {
            LinearGradient(0f, 0f, 0f, 30f, 0xFFBDBDBD.toInt(), 0xFF8A8A8A.toInt(), Shader.TileMode.CLAMP)
        }
        c.drawPath(path, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = OUT
        c.drawPath(path, p)
        if (active) {
            p.style = Paint.Style.FILL
            p.color = 0xFF2C5FA8.toInt()
            c.drawCircle(28f, 16f, 9f, p)
            p.color = GOLDC
            c.drawCircle(28f, 16f, 5f, p)
        }
        return bmp
    }

    private fun paintGoal(): Bitmap {
        val W = 240
        val H = 360
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, 0f, 360f, 0xFFF0DDB4.toInt(), 0xFFC9A468.toInt(), Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(10f, 10f, 230f, 350f), 10f, 10f, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 6f
        p.color = OUT
        c.drawRoundRect(RectF(10f, 10f, 230f, 350f), 10f, 10f, p)
        p.style = Paint.Style.FILL
        p.color = 0xFF17264A.toInt()
        val arch = Path()
        arch.moveTo(45f, 340f)
        arch.lineTo(45f, 150f)
        arch.quadTo(45f, 60f, 120f, 48f)
        arch.quadTo(195f, 60f, 195f, 150f)
        arch.lineTo(195f, 340f)
        arch.close()
        c.drawPath(arch, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 10f
        p.color = 0xFF1FA8C9.toInt()
        c.drawPath(arch, p)
        p.style = Paint.Style.FILL
        p.color = GOLDC
        var dy = 90f
        while (dy < 330f) {
            val d = Path()
            d.moveTo(120f, dy - 8f)
            d.lineTo(128f, dy)
            d.lineTo(120f, dy + 8f)
            d.lineTo(112f, dy)
            d.close()
            c.drawPath(d, p)
            dy += 48f
        }
        p.shader = RadialGradient(120f, 220f, 10f, 0x88FFE082.toInt(), 0x00FFE082.toInt(), Shader.TileMode.CLAMP)
        c.drawCircle(120f, 220f, 80f, p)
        p.shader = null
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, 20f, 0f, 60f, 0xFF1FA8C9.toInt(), 0xFF137A93.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(RectF(30f, 24f, 210f, 56f), p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 5f
        p.color = OUT
        c.drawRect(RectF(30f, 24f, 210f, 56f), p)
        p.style = Paint.Style.FILL
        p.color = GOLDC
        for (i in 0 until 5) {
            val x = 60f + i * 30f
            val d = Path()
            d.moveTo(x, 30f)
            d.lineTo(x + 8f, 40f)
            d.lineTo(x, 50f)
            d.lineTo(x - 8f, 40f)
            d.close()
            c.drawPath(d, p)
        }
        return bmp
    }

    fun init() {
        rostamIdle = listOf(
            paintRostam(Pose(breathe = 1.0f, armA = 10f, armB = -10f, capeFlap = 0.1f)),
            paintRostam(Pose(breathe = 1.035f, armA = 13f, armB = -13f, bob = 1.2f, capeFlap = 0.25f))
        )
        rostamRun = (0 until 6).map { i ->
            val ph = i / 6.0 * 2.0 * Math.PI
            val s = Math.sin(ph).toFloat()
            paintRostam(
                Pose(
                    hipA = 30f * s,
                    kneeA = (30f + 25f * Math.sin(ph + 1.4)).toFloat().coerceAtLeast(8f),
                    hipB = -30f * s,
                    kneeB = (30f + 25f * Math.sin(ph + 1.4 + Math.PI)).toFloat().coerceAtLeast(8f),
                    armA = -30f * s,
                    armB = 30f * s,
                    elbowA = 45f,
                    elbowB = 45f,
                    lean = -7f,
                    bob = Math.abs(s) * 2.5f,
                    capeFlap = s * 0.6f
                )
            )
        }
        rostamJump = paintRostam(Pose(hipA = 35f, kneeA = 65f, hipB = -18f, kneeB = 20f, armA = 125f, armB = 100f, elbowA = 55f, elbowB = 45f, lean = -4f, capeFlap = -0.8f))
        rostamFall = paintRostam(Pose(hipA = 22f, kneeA = 28f, hipB = -25f, kneeB = 15f, armA = 150f, armB = 130f, elbowA = 40f, elbowB = 35f, lean = 4f, capeFlap = 1f))
        rostamAttack = listOf(
            paintRostam(Pose(hipA = 12f, hipB = -12f, kneeA = 18f, kneeB = 10f, armA = -90f, elbowA = 15f, armB = 45f, elbowB = 55f, lean = -6f, attackQ = 0.15f, capeFlap = -0.5f)),
            paintRostam(Pose(hipA = 12f, hipB = -12f, kneeA = 18f, kneeB = 10f, armA = -20f, elbowA = 10f, armB = 45f, elbowB = 55f, lean = -6f, attackQ = 0.5f, capeFlap = -0.2f)),
            paintRostam(Pose(hipA = 12f, hipB = -12f, kneeA = 18f, kneeB = 10f, armA = 40f, elbowA = 8f, armB = 45f, elbowB = 55f, lean = -4f, attackQ = 0.85f, capeFlap = 0.1f))
        )
        rostamHurt = paintRostam(Pose(hipA = -8f, hipB = 8f, kneeA = 20f, kneeB = 12f, armA = 160f, armB = 155f, elbowA = 70f, elbowB = 70f, lean = 10f, face = 1, capeFlap = 1.2f))
        rostamCheer = listOf(
            paintRostam(Pose(armA = 155f, armB = 160f, elbowA = 10f, elbowB = 12f, face = 2, bob = 0f, breathe = 1.0f)),
            paintRostam(Pose(armA = 160f, armB = 165f, elbowA = 8f, elbowB = 10f, face = 2, bob = 2f, breathe = 1.03f))
        )
        divFrames = listOf(paintDiv(0), paintDiv(1))
        flyerFrames = listOf(paintFlyer(0), paintFlyer(1))
        coinFrames = listOf(paintCoin(1f), paintCoin(0.55f), paintCoin(0.12f), paintCoin(0.55f))
        jewelTex = paintJewel()
        brickTex = paintBrick()
        grassTex = paintGrass()
        waterTex = paintWater()
        flagOffTex = paintFlag(false)
        flagOnTex = paintFlag(true)
        goalTex = paintGoal()
    }
}
