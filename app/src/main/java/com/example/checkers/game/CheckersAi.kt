package com.example.checkers.game

import com.example.checkers.util.AppLogger

/** Комп'ютерний суперник: negamax з альфа-бета відсіканням. */
object CheckersAi {
    private const val INF = 1_000_000

    fun bestMove(board: Board, side: Side, depth: Int): Move? {
        val moves = board.legalMoves(side).shuffled() // випадковий вибір серед рівних ходів
        if (moves.isEmpty()) return null

        var best = moves.first()
        var bestScore = Int.MIN_VALUE
        var alpha = -INF
        for (m in moves) {
            val score = -negamax(board.apply(m), side.opposite(), depth - 1, -INF, -alpha)
            if (score > bestScore) {
                bestScore = score
                best = m
            }
            if (score > alpha) alpha = score
        }
        AppLogger.d("AI: глибина=$depth, оцінка=$bestScore, хід=${best.notation()}")
        return best
    }

    private fun negamax(b: Board, side: Side, depth: Int, alpha0: Int, beta: Int): Int {
        val moves = b.legalMoves(side)
        if (moves.isEmpty()) return -10_000 - depth // немає ходів - поразка
        if (depth <= 0) return evaluate(b, side)

        var alpha = alpha0
        for (m in moves) {
            val score = -negamax(b.apply(m), side.opposite(), depth - 1, -beta, -alpha)
            if (score >= beta) return score
            if (score > alpha) alpha = score
        }
        return alpha
    }

    /** Оцінка позиції з точки зору [side]: матеріал + просування + краї дошки. */
    private fun evaluate(b: Board, side: Side): Int {
        var score = 0
        for (r in 0 until Board.SIZE) for (c in 0 until Board.SIZE) {
            val p = b.at(r, c)
            val owner = p.side ?: continue
            var v = if (p.king) 175 else 100
            if (!p.king) {
                val advance = if (owner == Side.WHITE) 7 - r else r
                v += advance * 4
            }
            if (c == 0 || c == 7) v += 3
            score += if (owner == side) v else -v
        }
        return score
    }
}