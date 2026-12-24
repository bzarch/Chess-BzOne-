package com.example.renderer3d

import android.opengl.GLES20
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal class HdMesh(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val vertexCount: Int
)

/**
 * Shared GLES2 shader drawing context passed from Chess3DRenderer
 * into modular StageScene3D routines (characters, props, crowd, FX).
 */
internal class HdDrawContext(
    private val vpMat: FloatArray,
    private val aPos: Int,
    private val aNorm: Int,
    private val uMvp: Int,
    private val uModel: Int,
    private val uColor: Int,
    private val uAlpha: Int,
    private val uShininess: Int,
    private val uMetallic: Int,
    private val uTextureMode: Int,
    private val uNormInvSq: Int = -1
) {
    private val modelMat = FloatArray(16)
    private val mvpMat = FloatArray(16)

    fun setMaterial(shininess: Float, metallic: Float, textureMode: Float = 0f) {
        GLES20.glUniform1f(uShininess, shininess)
        GLES20.glUniform1f(uMetallic, metallic)
        GLES20.glUniform1f(uTextureMode, textureMode)
    }

    fun draw(
        mesh: HdMesh,
        tx: Float,
        ty: Float,
        tz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rgb: FloatArray,
        alpha: Float = 1f,
        rotYDeg: Float = 0f,
        rotXDeg: Float = 0f,
        rotZDeg: Float = 0f
    ) {
        Matrix.setIdentityM(modelMat, 0)
        Matrix.translateM(modelMat, 0, tx, ty, tz)
        if (rotYDeg != 0f) Matrix.rotateM(modelMat, 0, rotYDeg, 0f, 1f, 0f)
        if (rotXDeg != 0f) Matrix.rotateM(modelMat, 0, rotXDeg, 1f, 0f, 0f)
        if (rotZDeg != 0f) Matrix.rotateM(modelMat, 0, rotZDeg, 0f, 0f, 1f)
        Matrix.scaleM(modelMat, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMat, 0, vpMat, 0, modelMat, 0)

        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvpMat, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMat, 0)
        if (uNormInvSq >= 0) {
            val ix = 1f / (sx * sx).coerceAtLeast(1e-4f)
            val iy = 1f / (sy * sy).coerceAtLeast(1e-4f)
            val iz = 1f / (sz * sz).coerceAtLeast(1e-4f)
            GLES20.glUniform3f(uNormInvSq, ix, iy, iz)
        }
        GLES20.glUniform3f(uColor, rgb[0], rgb[1], rgb[2])
        GLES20.glUniform1f(uAlpha, alpha)

        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(aNorm)
        GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aNorm)
    }
}

internal class HdPrimitiveLibrary(
    val sphere: HdMesh,
    val capsule: HdMesh,
    val cylinder: HdMesh,
    val cone: HdMesh,
    val torus: HdMesh,
    val box: HdMesh,
    val disc: HdMesh,
    val ring: HdMesh,
    val trophyCup: HdMesh
) {
    companion object {
        fun build(highDetail: Boolean): HdPrimitiveLibrary {
            val seg = if (highDetail) 24 else 16
            val stacks = if (highDetail) 16 else 10
            return HdPrimitiveLibrary(
                sphere = HdMeshBuilder.createSphere(seg, stacks),
                capsule = HdMeshBuilder.createCapsule(seg, halfHeight = 0.5f, radius = 0.5f),
                cylinder = HdMeshBuilder.createCylinder(seg),
                cone = HdMeshBuilder.createCone(seg),
                torus = HdMeshBuilder.createTorus(seg, if (highDetail) 14 else 10, majorR = 0.5f, minorR = 0.14f),
                box = HdMeshBuilder.createBox(),
                disc = HdMeshBuilder.createDisc(seg),
                ring = HdMeshBuilder.createRing(seg, 0.72f, 1.0f),
                trophyCup = HdMeshBuilder.createLathe(
                    listOf(
                        0.0f to 0.36f, 0.08f to 0.36f, 0.14f to 0.24f, 0.26f to 0.10f,
                        0.48f to 0.10f, 0.58f to 0.28f, 0.86f to 0.34f, 1.0f to 0.40f, 1.04f to 0.32f
                    ),
                    seg
                )
            )
        }
    }
}

internal object HdMeshBuilder {
    fun createBox(): HdMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        fun face(nx: Float, ny: Float, nz: Float, vararg pts: FloatArray) {
            val idx = intArrayOf(0, 1, 2, 0, 2, 3)
            for (i in idx) {
                v.add(pts[i][0]); v.add(pts[i][1]); v.add(pts[i][2])
                n.add(nx); n.add(ny); n.add(nz)
            }
        }
        val h = 0.5f
        face(0f, 1f, 0f, floatArrayOf(-h, h, h), floatArrayOf(h, h, h), floatArrayOf(h, h, -h), floatArrayOf(-h, h, -h))
        face(0f, -1f, 0f, floatArrayOf(-h, -h, -h), floatArrayOf(h, -h, -h), floatArrayOf(h, -h, h), floatArrayOf(-h, -h, h))
        face(0f, 0f, 1f, floatArrayOf(-h, -h, h), floatArrayOf(h, -h, h), floatArrayOf(h, h, h), floatArrayOf(-h, h, h))
        face(0f, 0f, -1f, floatArrayOf(h, -h, -h), floatArrayOf(-h, -h, -h), floatArrayOf(-h, h, -h), floatArrayOf(h, h, -h))
        face(1f, 0f, 0f, floatArrayOf(h, -h, h), floatArrayOf(h, -h, -h), floatArrayOf(h, h, -h), floatArrayOf(h, h, h))
        face(-1f, 0f, 0f, floatArrayOf(-h, -h, -h), floatArrayOf(-h, -h, h), floatArrayOf(-h, h, h), floatArrayOf(-h, h, -h))
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createDisc(segments: Int): HdMesh {
        val v = FloatArray(segments * 9)
        val n = FloatArray(segments * 9)
        var idx = 0
        for (i in 0 until segments) {
            val a0 = 2.0 * PI * i / segments
            val a1 = 2.0 * PI * (i + 1) / segments
            v[idx] = 0f; v[idx + 1] = 0f; v[idx + 2] = 0f
            v[idx + 3] = cos(a0).toFloat(); v[idx + 4] = 0f; v[idx + 5] = sin(a0).toFloat()
            v[idx + 6] = cos(a1).toFloat(); v[idx + 7] = 0f; v[idx + 8] = sin(a1).toFloat()
            n[idx + 1] = 1f; n[idx + 4] = 1f; n[idx + 7] = 1f
            idx += 9
        }
        return toMesh(v, n)
    }

    fun createRing(segments: Int, innerRadius: Float, outerRadius: Float): HdMesh {
        val v = FloatArray(segments * 18)
        val n = FloatArray(segments * 18)
        var idx = 0
        for (i in 0 until segments) {
            val a0 = 2.0 * PI * i / segments
            val a1 = 2.0 * PI * (i + 1) / segments
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            v[idx] = innerRadius * c0; v[idx + 1] = 0f; v[idx + 2] = innerRadius * s0
            v[idx + 3] = outerRadius * c0; v[idx + 4] = 0f; v[idx + 5] = outerRadius * s0
            v[idx + 6] = outerRadius * c1; v[idx + 7] = 0f; v[idx + 8] = outerRadius * s1
            v[idx + 9] = innerRadius * c0; v[idx + 10] = 0f; v[idx + 11] = innerRadius * s0
            v[idx + 12] = outerRadius * c1; v[idx + 13] = 0f; v[idx + 14] = outerRadius * s1
            v[idx + 15] = innerRadius * c1; v[idx + 16] = 0f; v[idx + 17] = innerRadius * s1
            for (k in 0 until 6) n[idx + k * 3 + 1] = 1f
            idx += 18
        }
        return toMesh(v, n)
    }

    fun createSphere(slices: Int, stacks: Int): HdMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        fun addVert(theta: Double, phi: Double) {
            val x = (sin(phi) * cos(theta)).toFloat()
            val y = cos(phi).toFloat()
            val z = (sin(phi) * sin(theta)).toFloat()
            v.add(x * 0.5f); v.add(y * 0.5f); v.add(z * 0.5f)
            n.add(x); n.add(y); n.add(z)
        }
        for (st in 0 until stacks) {
            val p0 = PI * st / stacks
            val p1 = PI * (st + 1) / stacks
            for (sl in 0 until slices) {
                val t0 = 2.0 * PI * sl / slices
                val t1 = 2.0 * PI * (sl + 1) / slices
                addVert(t0, p0); addVert(t1, p0); addVert(t1, p1)
                addVert(t0, p0); addVert(t1, p1); addVert(t0, p1)
            }
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createCylinder(segments: Int): HdMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        val h = 0.5f
        val r = 0.5f
        for (i in 0 until segments) {
            val a0 = 2.0 * PI * i / segments
            val a1 = 2.0 * PI * (i + 1) / segments
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            // Side
            v.add(r * c0); v.add(-h); v.add(r * s0); n.add(c0); n.add(0f); n.add(s0)
            v.add(r * c1); v.add(-h); v.add(r * s1); n.add(c1); n.add(0f); n.add(s1)
            v.add(r * c1); v.add(h); v.add(r * s1); n.add(c1); n.add(0f); n.add(s1)
            v.add(r * c0); v.add(-h); v.add(r * s0); n.add(c0); n.add(0f); n.add(s0)
            v.add(r * c1); v.add(h); v.add(r * s1); n.add(c1); n.add(0f); n.add(s1)
            v.add(r * c0); v.add(h); v.add(r * s0); n.add(c0); n.add(0f); n.add(s0)
            // Top cap
            v.add(0f); v.add(h); v.add(0f); n.add(0f); n.add(1f); n.add(0f)
            v.add(r * c0); v.add(h); v.add(r * s0); n.add(0f); n.add(1f); n.add(0f)
            v.add(r * c1); v.add(h); v.add(r * s1); n.add(0f); n.add(1f); n.add(0f)
            // Bottom cap
            v.add(0f); v.add(-h); v.add(0f); n.add(0f); n.add(-1f); n.add(0f)
            v.add(r * c1); v.add(-h); v.add(r * s1); n.add(0f); n.add(-1f); n.add(0f)
            v.add(r * c0); v.add(-h); v.add(r * s0); n.add(0f); n.add(-1f); n.add(0f)
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createCapsule(segments: Int, halfHeight: Float, radius: Float): HdMesh {
        val profile = mutableListOf<Pair<Float, Float>>()
        val capSteps = 4
        for (i in 0..capSteps) {
            val a = -PI / 2.0 + (PI / 2.0) * (i.toDouble() / capSteps)
            profile.add((-halfHeight * 0.55f + (sin(a) * radius * 0.45f).toFloat()) to (cos(a) * radius).toFloat().coerceAtLeast(0.01f))
        }
        for (i in 0..capSteps) {
            val a = (PI / 2.0) * (i.toDouble() / capSteps)
            profile.add((halfHeight * 0.55f + (sin(a) * radius * 0.45f).toFloat()) to (cos(a) * radius).toFloat().coerceAtLeast(0.01f))
        }
        return createLathe(profile, segments)
    }

    fun createCone(segments: Int): HdMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        val r = 0.5f
        val h = 0.5f
        val slope = 0.45f
        for (i in 0 until segments) {
            val a0 = 2.0 * PI * i / segments
            val a1 = 2.0 * PI * (i + 1) / segments
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            val nx0 = c0; val nx1 = c1; val ny = slope
            val l0 = sqrt(nx0 * nx0 + ny * ny + s0 * s0)
            val l1 = sqrt(nx1 * nx1 + ny * ny + s1 * s1)
            v.add(0f); v.add(h); v.add(0f); n.add((nx0 + nx1) / 2f); n.add(ny); n.add((s0 + s1) / 2f)
            v.add(r * c1); v.add(-h); v.add(r * s1); n.add(nx1 / l1); n.add(ny / l1); n.add(s1 / l1)
            v.add(r * c0); v.add(-h); v.add(r * s0); n.add(nx0 / l0); n.add(ny / l0); n.add(s0 / l0)
            // Base cap
            v.add(0f); v.add(-h); v.add(0f); n.add(0f); n.add(-1f); n.add(0f)
            v.add(r * c0); v.add(-h); v.add(r * s0); n.add(0f); n.add(-1f); n.add(0f)
            v.add(r * c1); v.add(-h); v.add(r * s1); n.add(0f); n.add(-1f); n.add(0f)
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createTorus(majorSeg: Int, minorSeg: Int, majorR: Float, minorR: Float): HdMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        fun emit(u: Double, w: Double) {
            val cu = cos(u).toFloat(); val su = sin(u).toFloat()
            val cw = cos(w).toFloat(); val sw = sin(w).toFloat()
            val r = majorR + minorR * cw
            v.add(r * cu); v.add(minorR * sw); v.add(r * su)
            n.add(cw * cu); n.add(sw); n.add(cw * su)
        }
        for (i in 0 until majorSeg) {
            val u0 = 2.0 * PI * i / majorSeg
            val u1 = 2.0 * PI * (i + 1) / majorSeg
            for (j in 0 until minorSeg) {
                val w0 = 2.0 * PI * j / minorSeg
                val w1 = 2.0 * PI * (j + 1) / minorSeg
                emit(u0, w0); emit(u1, w0); emit(u1, w1)
                emit(u0, w0); emit(u1, w1); emit(u0, w1)
            }
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createLathe(profile: List<Pair<Float, Float>>, segments: Int): HdMesh {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        for (p in 0 until profile.size - 1) {
            val (y0, r0) = profile[p]
            val (y1, r1) = profile[p + 1]
            val slope = r0 - r1
            val dy = (y1 - y0).coerceAtLeast(0.01f)
            val nLen = sqrt(slope * slope + dy * dy)
            val ny = slope / nLen
            val nr = dy / nLen
            for (s in 0 until segments) {
                val a0 = 2.0 * PI * s / segments
                val a1 = 2.0 * PI * (s + 1) / segments
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                v.add(r0 * c0); v.add(y0); v.add(r0 * s0); n.add(nr * c0); n.add(ny); n.add(nr * s0)
                v.add(r0 * c1); v.add(y0); v.add(r0 * s1); n.add(nr * c1); n.add(ny); n.add(nr * s1)
                v.add(r1 * c1); v.add(y1); v.add(r1 * s1); n.add(nr * c1); n.add(ny); n.add(nr * s1)
                v.add(r0 * c0); v.add(y0); v.add(r0 * s0); n.add(nr * c0); n.add(ny); n.add(nr * s0)
                v.add(r1 * c1); v.add(y1); v.add(r1 * s1); n.add(nr * c1); n.add(ny); n.add(nr * s1)
                v.add(r1 * c0); v.add(y1); v.add(r1 * s0); n.add(nr * c0); n.add(ny); n.add(nr * s0)
            }
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    private fun toMesh(v: FloatArray, n: FloatArray): HdMesh {
        val vb = ByteBuffer.allocateDirect(v.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(v); position(0) }
        val nb = ByteBuffer.allocateDirect(n.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(n); position(0) }
        return HdMesh(vb, nb, v.size / 3)
    }
}
