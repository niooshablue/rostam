package com.niooshablue.rostam

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader

object Art {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    fun skyBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(1024, 720, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        p.shader = LinearGradient(0f, 0f, 0f, 720f, 0xFF87CEEB.toInt(), 0xFFFDEBC8.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, 1024f, 720f, p)
        p.shader = null
        p.color = 0x33FFE082.toInt()
        c.drawCircle(880f, 130f, 95f, p)
        p.color = 0x66FFE082.toInt()
        c.drawCircle(880f, 130f, 70f, p)
        p.color = 0xFFFFF3D6.toInt()
        c.drawCircle(880f, 130f, 52f, p)
        p.color = 0x55FFFFFF.toInt()
        c.drawOval(RectF(120f, 120f, 420f, 175f), p)
        c.drawOval(RectF(220f, 100f, 520f, 150f), p)
        c.drawOval(RectF(560f, 210f, 800f, 250f), p)
        return bmp
    }

    fun skylineBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(512, 720, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = 0xFFAFCBD9.toInt()
        c.drawRect(40f, 320f, 62f, 560f, p)
        c.drawRect(398f, 320f, 420f, 560f, p)
        c.drawArc(RectF(130f, 350f, 350f, 570f), 180f, 180f, true, p)
        c.drawRect(130f, 460f, 350f, 560f, p)
        p.color = 0xFF8FC4D6.toInt()
        c.drawArc(RectF(196f, 380f, 316f, 570f), 150f, 240f, true, p)
        p.color = 0xFFAFCBD9.toInt()
        c.drawRect(206f, 430f, 306f, 560f, p)
        p.color = 0xFFD4A017.toInt()
        c.drawRect(254f, 300f, 258f, 330f, p)
        p.color = 0xFF9DBECF.toInt()
        c.drawRect(0f, 540f, 512f, 560f, p)
        return bmp
    }

    fun arcadeBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(256, 720, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        p.style = Paint.Style.FILL
        p.shader = null
        p.color = 0xFFE3C89A.toInt()
        c.drawRect(0f, 430f, 256f, 700f, p)
        p.color = 0xFFD4B483.toInt()
        c.drawRect(0f, 430f, 256f, 444f, p)
        val nicheL = 48f
        val nicheR = 208f
        val nicheT = 470f
        p.color = 0xFFB98A55.toInt()
        c.drawArc(RectF(nicheL, nicheT, nicheR, nicheT + 160f), 180f, 180f, true, p)
        c.drawRect(nicheL, nicheT + 80f, nicheR, 700f, p)
        p.color = 0xFF1FA8C9.toInt()
        c.drawRect(nicheL - 8f, nicheT - 6f, nicheR + 8f, nicheT + 6f, p)
        p.color = 0xFF274472.toInt()
        c.drawRect(0f, 640f, 256f, 660f, p)
        p.color = 0xFFFFD54F.toInt()
        var dx = 8f
        while (dx < 256f) {
            val d = Path()
            d.moveTo(dx, 644f)
            d.lineTo(dx + 6f, 650f)
            d.lineTo(dx, 656f)
            d.lineTo(dx - 6f, 650f)
            d.close()
            c.drawPath(d, p)
            dx += 24f
        }
        return bmp
    }
}
