package com.example.checkers.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.checkers.game.Board
import com.example.checkers.game.Move
import com.example.checkers.game.Piece
import com.example.checkers.game.Pos
import com.example.checkers.game.Side

/** Власний View: малює дошку, шашки, підсвічування ходів і обробляє дотики. */
class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var board: Board = Board.initial()
    var selected: Pos? = null
    var targets: Set<Pos> = emptySet()
    var movable: Set<Pos> = emptySet()
    var lastMove: Move? = null
    var onCellClick: ((Pos) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clip = Path()
    private val crown = Path()

    private val lightSquare = 0xFFF0D9B5.toInt()
    private val darkSquare = 0xFFA66A3F.toInt()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        val cell = width / 8f
        val trail = lastMove?.path?.toSet() ?: emptySet()

        // Заокруглені кути дошки
        clip.reset()
        val radius = 18 * density
        clip.addRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(clip)

        paint.style = Paint.Style.FILL
        for (r in 0 until 8) for (c in 0 until 8) {
            val left = c * cell
            val top = r * cell
            paint.shader = null
            paint.color = if ((r + c) % 2 == 0) lightSquare else darkSquare
            canvas.drawRect(left, top, left + cell, top + cell, paint)

            val pos = Pos(r, c)
            if (pos in trail) {
                paint.color = 0x55F4D03F
                canvas.drawRect(left, top, left + cell, top + cell, paint)
            }
            if (pos == selected) {
                paint.color = 0x8858D68D.toInt()
                canvas.drawRect(left, top, left + cell, top + cell, paint)
            }
        }
        canvas.restore()

        // Шашки
        for (r in 0 until 8) for (c in 0 until 8) {
            val p = board.at(r, c)
            if (p == Piece.EMPTY) continue
            val cx = c * cell + cell / 2
            val cy = r * cell + cell / 2
            drawPiece(canvas, cx, cy, cell * 0.38f, p)
            if (Pos(r, c) in movable) {
                paint.shader = null
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.5f * density
                paint.color = 0xDDF4D03F.toInt()
                canvas.drawCircle(cx, cy, cell * 0.44f, paint)
                paint.style = Paint.Style.FILL
            }
        }

        // Можливі ходи
        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.color = 0xBB2ECC71.toInt()
        for (t in targets) {
            canvas.drawCircle(t.c * cell + cell / 2, t.r * cell + cell / 2, cell * 0.17f, paint)
        }
    }

    private fun drawPiece(canvas: Canvas, cx: Float, cy: Float, rad: Float, p: Piece) {
        // Тінь
        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.color = 0x55000000
        canvas.drawCircle(cx, cy + rad * 0.12f, rad, paint)

        // Корпус з градієнтом
        val white = p.side == Side.WHITE
        val colors = if (white)
            intArrayOf(0xFFFFFFFF.toInt(), 0xFFE6D8C0.toInt(), 0xFFB9A68A.toInt())
        else
            intArrayOf(0xFF707070.toInt(), 0xFF2E2E2E.toInt(), 0xFF0E0E0E.toInt())
        paint.shader = RadialGradient(
            cx - rad * 0.3f, cy - rad * 0.3f, rad * 1.5f,
            colors, floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, rad, paint)
        paint.shader = null

        // Внутрішнє кільце
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f * density
        paint.color = if (white) 0x66856B4A else 0x66FFFFFF
        canvas.drawCircle(cx, cy, rad * 0.68f, paint)
        paint.style = Paint.Style.FILL

        // Корона для дамки
        if (p.king) {
            val k = rad
            crown.reset()
            crown.moveTo(cx - 0.45f * k, cy + 0.28f * k)
            crown.lineTo(cx - 0.45f * k, cy - 0.30f * k)
            crown.lineTo(cx - 0.22f * k, cy - 0.02f * k)
            crown.lineTo(cx, cy - 0.42f * k)
            crown.lineTo(cx + 0.22f * k, cy - 0.02f * k)
            crown.lineTo(cx + 0.45f * k, cy - 0.30f * k)
            crown.lineTo(cx + 0.45f * k, cy + 0.28f * k)
            crown.close()
            paint.color = 0xFFF5B82E.toInt()
            canvas.drawPath(crown, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                val cell = width / 8f
                val c = (event.x / cell).toInt()
                val r = (event.y / cell).toInt()
                if (r in 0..7 && c in 0..7) onCellClick?.invoke(Pos(r, c))
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}