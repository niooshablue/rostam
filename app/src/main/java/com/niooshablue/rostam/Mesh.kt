package com.niooshablue.rostam

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder

class Mesh(data: FloatArray) {
    private var vbo = 0
    private var count = 0

    init {
        count = data.size / 6
        val buf = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        buf.put(data)
        buf.position(0)
        val ids = IntArray(1)
        GLES20.glGenBuffers(1, ids, 0)
        vbo = ids[0]
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, data.size * 4, buf, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }

    fun draw(posLoc: Int, norLoc: Int) {
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 24, 0)
        if (norLoc >= 0) {
            GLES20.glEnableVertexAttribArray(norLoc)
            GLES20.glVertexAttribPointer(norLoc, 3, GLES20.GL_FLOAT, false, 24, 12)
        }
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, count)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }
}

class TexQuad {
    private var vbo = 0

    fun upload() {
        val data = floatArrayOf(
            0f, 0f, 0f, 0f, 1f, 0f, 1f, 0f, 1f, 1f, 1f, 1f,
            0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, 0f, 1f, 0f, 1f
        )
        val buf = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        buf.put(data)
        buf.position(0)
        val ids = IntArray(1)
        GLES20.glGenBuffers(1, ids, 0)
        vbo = ids[0]
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, data.size * 4, buf, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }

    fun draw(posLoc: Int, uvLoc: Int) {
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 20, 0)
        GLES20.glEnableVertexAttribArray(uvLoc)
        GLES20.glVertexAttribPointer(uvLoc, 2, GLES20.GL_FLOAT, false, 20, 12)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }
}

object Geo {
    fun box(w: Float, h: Float, d: Float): FloatArray {
        val x = w / 2f
        val y = h / 2f
        val z = d / 2f
        val out = ArrayList<Float>(36 * 6)
        fun face(v: Array<FloatArray>, n: FloatArray) {
            val idx = intArrayOf(0, 1, 2, 0, 2, 3)
            for (i in idx) {
                val p = v[i]
                out.add(p[0]); out.add(p[1]); out.add(p[2])
                out.add(n[0]); out.add(n[1]); out.add(n[2])
            }
        }
        face(arrayOf(floatArrayOf(-x, -y, z), floatArrayOf(x, -y, z), floatArrayOf(x, y, z), floatArrayOf(-x, y, z)), floatArrayOf(0f, 0f, 1f))
        face(arrayOf(floatArrayOf(x, -y, -z), floatArrayOf(-x, -y, -z), floatArrayOf(-x, y, -z), floatArrayOf(x, y, -z)), floatArrayOf(0f, 0f, -1f))
        face(arrayOf(floatArrayOf(x, -y, z), floatArrayOf(x, -y, -z), floatArrayOf(x, y, -z), floatArrayOf(x, y, z)), floatArrayOf(1f, 0f, 0f))
        face(arrayOf(floatArrayOf(-x, -y, -z), floatArrayOf(-x, -y, z), floatArrayOf(-x, y, z), floatArrayOf(-x, y, -z)), floatArrayOf(-1f, 0f, 0f))
        face(arrayOf(floatArrayOf(-x, y, z), floatArrayOf(x, y, z), floatArrayOf(x, y, -z), floatArrayOf(-x, y, -z)), floatArrayOf(0f, 1f, 0f))
        face(arrayOf(floatArrayOf(-x, -y, -z), floatArrayOf(x, -y, -z), floatArrayOf(x, -y, z), floatArrayOf(-x, -y, z)), floatArrayOf(0f, -1f, 0f))
        return out.toFloatArray()
    }

    fun cylinder(r: Float, h: Float, seg: Int): FloatArray {
        val out = ArrayList<Float>(seg * 24)
        fun v(px: Float, py: Float, pz: Float, nx: Float, ny: Float, nz: Float) {
            out.add(px); out.add(py); out.add(pz)
            out.add(nx); out.add(ny); out.add(nz)
        }
        for (i in 0 until seg) {
            val a0 = 2.0 * Math.PI * i / seg
            val a1 = 2.0 * Math.PI * (i + 1) / seg
            val x0 = (r * Math.sin(a0)).toFloat()
            val z0 = (r * Math.cos(a0)).toFloat()
            val x1 = (r * Math.sin(a1)).toFloat()
            val z1 = (r * Math.cos(a1)).toFloat()
            val n0x = Math.sin(a0).toFloat()
            val n0z = Math.cos(a0).toFloat()
            val n1x = Math.sin(a1).toFloat()
            val n1z = Math.cos(a1).toFloat()
            v(x0, 0f, z0, n0x, 0f, n0z)
            v(x1, 0f, z1, n1x, 0f, n1z)
            v(x1, h, z1, n1x, 0f, n1z)
            v(x0, 0f, z0, n0x, 0f, n0z)
            v(x1, h, z1, n1x, 0f, n1z)
            v(x0, h, z0, n0x, 0f, n0z)
            v(0f, h, 0f, 0f, 1f, 0f)
            v(x1, h, z1, 0f, 1f, 0f)
            v(x0, h, z0, 0f, 1f, 0f)
            v(0f, 0f, 0f, 0f, -1f, 0f)
            v(x0, 0f, z0, 0f, -1f, 0f)
            v(x1, 0f, z1, 0f, -1f, 0f)
        }
        return out.toFloatArray()
    }

    fun sphere(r: Float, stacks: Int, slices: Int): FloatArray {
        val out = ArrayList<Float>(stacks * slices * 18)
        fun pt(th: Double, ph: Double): FloatArray {
            val sy = Math.cos(th)
            val sr = Math.sin(th)
            return floatArrayOf(
                (r * sr * Math.sin(ph)).toFloat(),
                (r * sy).toFloat(),
                (r * sr * Math.cos(ph)).toFloat()
            )
        }
        fun tri(a: FloatArray, b: FloatArray, c: FloatArray) {
            val list = arrayOf(a, b, c)
            for (p in list) {
                val len = kotlin.math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2])
                val l = if (len == 0f) 1f else len
                out.add(p[0]); out.add(p[1]); out.add(p[2])
                out.add(p[0] / l); out.add(p[1] / l); out.add(p[2] / l)
            }
        }
        for (i in 0 until stacks) {
            val t0 = Math.PI * i / stacks
            val t1 = Math.PI * (i + 1) / stacks
            for (j in 0 until slices) {
                val p0 = 2.0 * Math.PI * j / slices
                val p1 = 2.0 * Math.PI * (j + 1) / slices
                val a = pt(t0, p0)
                val b = pt(t0, p1)
                val c = pt(t1, p0)
                val d = pt(t1, p1)
                tri(a, b, d)
                tri(a, d, c)
            }
        }
        return out.toFloatArray()
    }

    fun cone(r: Float, h: Float, seg: Int): FloatArray {
        val out = ArrayList<Float>(seg * 18)
        fun v(px: Float, py: Float, pz: Float, nx: Float, ny: Float, nz: Float) {
            out.add(px); out.add(py); out.add(pz)
            out.add(nx); out.add(ny); out.add(nz)
        }
        for (i in 0 until seg) {
            val a0 = 2.0 * Math.PI * i / seg
            val a1 = 2.0 * Math.PI * (i + 1) / seg
            val x0 = (r * Math.sin(a0)).toFloat()
            val z0 = (r * Math.cos(a0)).toFloat()
            val x1 = (r * Math.sin(a1)).toFloat()
            val z1 = (r * Math.cos(a1)).toFloat()
            var n0x = (Math.sin(a0) * h).toFloat()
            var n0y = r
            var n0z = (Math.cos(a0) * h).toFloat()
            var l0 = kotlin.math.sqrt(n0x * n0x + n0y * n0y + n0z * n0z)
            n0x /= l0; n0y /= l0; n0z /= l0
            var n1x = (Math.sin(a1) * h).toFloat()
            var n1y = r
            var n1z = (Math.cos(a1) * h).toFloat()
            var l1 = kotlin.math.sqrt(n1x * n1x + n1y * n1y + n1z * n1z)
            n1x /= l1; n1y /= l1; n1z /= l1
            v(0f, h, 0f, (n0x + n1x) / 2f, (n0y + n1y) / 2f, (n0z + n1z) / 2f)
            v(x0, 0f, z0, n0x, n0y, n0z)
            v(x1, 0f, z1, n1x, n1y, n1z)
            v(0f, 0f, 0f, 0f, -1f, 0f)
            v(x0, 0f, z0, 0f, -1f, 0f)
            v(x1, 0f, z1, 0f, -1f, 0f)
        }
        return out.toFloatArray()
    }

    fun octahedron(r: Float): FloatArray {
        val top = floatArrayOf(0f, r, 0f)
        val bot = floatArrayOf(0f, -r, 0f)
        val px = floatArrayOf(r, 0f, 0f)
        val nx = floatArrayOf(-r, 0f, 0f)
        val pz = floatArrayOf(0f, 0f, r)
        val nz = floatArrayOf(0f, 0f, -r)
        val out = ArrayList<Float>(8 * 18)
        fun tri(a: FloatArray, b: FloatArray, c: FloatArray) {
            var cx = (a[0] + b[0] + c[0]) / 3f
            var cy = (a[1] + b[1] + c[1]) / 3f
            var cz = (a[2] + b[2] + c[2]) / 3f
            val l = kotlin.math.sqrt(cx * cx + cy * cy + cz * cz)
            cx /= l; cy /= l; cz /= l
            for (p in arrayOf(a, b, c)) {
                out.add(p[0]); out.add(p[1]); out.add(p[2])
                out.add(cx); out.add(cy); out.add(cz)
            }
        }
        tri(top, px, pz)
        tri(top, pz, nx)
        tri(top, nx, nz)
        tri(top, nz, px)
        tri(bot, pz, px)
        tri(bot, nx, pz)
        tri(bot, nz, nx)
        tri(bot, px, nz)
        return out.toFloatArray()
    }

    fun discY(r: Float, seg: Int): FloatArray {
        val out = ArrayList<Float>(seg * 18)
        fun v(px: Float, py: Float, pz: Float) {
            out.add(px); out.add(py); out.add(pz)
            out.add(0f); out.add(1f); out.add(0f)
        }
        for (i in 0 until seg) {
            val a0 = 2.0 * Math.PI * i / seg
            val a1 = 2.0 * Math.PI * (i + 1) / seg
            v(0f, 0f, 0f)
            v((r * Math.sin(a1)).toFloat(), 0f, (r * Math.cos(a1)).toFloat())
            v((r * Math.sin(a0)).toFloat(), 0f, (r * Math.cos(a0)).toFloat())
        }
        return out.toFloatArray()
    }

    fun arcBand(rIn: Float, rOut: Float, degSpan: Float): FloatArray {
        val out = ArrayList<Float>()
        val n = 16
        fun v(px: Float, py: Float, pz: Float) {
            out.add(px); out.add(py); out.add(pz)
            out.add(0f); out.add(0f); out.add(1f)
        }
        for (i in 0 until n) {
            val a0 = Math.toRadians(-degSpan / 2.0 + degSpan * i / n)
            val a1 = Math.toRadians(-degSpan / 2.0 + degSpan * (i + 1) / n)
            val ox0 = (rOut * Math.cos(a0)).toFloat()
            val oy0 = (rOut * Math.sin(a0)).toFloat()
            val ox1 = (rOut * Math.cos(a1)).toFloat()
            val oy1 = (rOut * Math.sin(a1)).toFloat()
            val ix0 = (rIn * Math.cos(a0)).toFloat()
            val iy0 = (rIn * Math.sin(a0)).toFloat()
            val ix1 = (rIn * Math.cos(a1)).toFloat()
            val iy1 = (rIn * Math.sin(a1)).toFloat()
            v(ox0, oy0, 0f)
            v(ox1, oy1, 0f)
            v(ix1, iy1, 0f)
            v(ox0, oy0, 0f)
            v(ix1, iy1, 0f)
            v(ix0, iy0, 0f)
        }
        return out.toFloatArray()
    }
}
