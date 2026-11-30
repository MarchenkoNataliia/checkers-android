package com.example.checkers.game

/**
 * Дошка 8x8. Правила (англійські шашки): прості ходять уперед по діагоналі,
 * б'ють уперед і назад, дамка ходить і б'є на одну клітинку в усі боки.
 * Взяття обов'язкове, серії взяттів (мульти-стрибок) підтримуються.
 */
class Board private constructor(private val cells: Array<Array<Piece>>) {

    companion object {
        const val SIZE = 8

        fun initial(): Board {
            val c = Array(SIZE) { r ->
                Array(SIZE) { col ->
                    when {
                        (r + col) % 2 == 0 -> Piece.EMPTY
                        r < 3 -> Piece.BLACK_MAN
                        r > 4 -> Piece.WHITE_MAN
                        else -> Piece.EMPTY
                    }
                }
            }
            return Board(c)
        }

        private fun inside(r: Int, c: Int) = r in 0 until SIZE && c in 0 until SIZE
        private fun lastRow(side: Side) = if (side == Side.WHITE) 0 else SIZE - 1

        private fun directions(p: Piece): List<Pair<Int, Int>> = when {
            p.king -> listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
            p.side == Side.WHITE -> listOf(-1 to -1, -1 to 1)
            else -> listOf(1 to -1, 1 to 1)
        }
    }

    operator fun get(p: Pos): Piece = cells[p.r][p.c]
    fun at(r: Int, c: Int): Piece = cells[r][c]

    fun count(side: Side): Int = cells.sumOf { row -> row.count { it.side == side } }

    fun apply(m: Move): Board {
        val n = Array(SIZE) { cells[it].clone() }
        val piece = n[m.from.r][m.from.c]
        n[m.from.r][m.from.c] = Piece.EMPTY
        m.captured.forEach { n[it.r][it.c] = Piece.EMPTY }
        val side = piece.side!!
        val promoted = !piece.king && m.to.r == lastRow(side)
        n[m.to.r][m.to.c] = if (promoted) Piece.king(side) else piece
        return Board(n)
    }

    fun legalMoves(side: Side): List<Move> {
        val jumps = mutableListOf<Move>()
        val steps = mutableListOf<Move>()
        for (r in 0 until SIZE) for (c in 0 until SIZE) {
            val p = cells[r][c]
            if (p.side != side) continue
            val start = Pos(r, c)

            val work = Array(SIZE) { cells[it].clone() }
            work[r][c] = Piece.EMPTY
            collectJumps(start, p, work, listOf(start), emptyList(), jumps)

            for ((dr, dc) in directions(p)) {
                val nr = r + dr
                val nc = c + dc
                if (inside(nr, nc) && cells[nr][nc] == Piece.EMPTY) {
                    steps.add(Move(listOf(start, Pos(nr, nc)), emptyList()))
                }
            }
        }
        // Взяття обов'язкове
        return if (jumps.isNotEmpty()) jumps else steps
    }

    private fun collectJumps(
        start: Pos,
        piece: Piece,
        work: Array<Array<Piece>>,
        path: List<Pos>,
        captured: List<Pos>,
        out: MutableList<Move>
    ) {
        val side = piece.side!!
        var found = false
        for ((dr, dc) in directions(piece)) {
            val mid = Pos(start.r + dr, start.c + dc)
            val land = Pos(start.r + 2 * dr, start.c + 2 * dc)
            if (!inside(land.r, land.c)) continue
            val victim = work[mid.r][mid.c]
            if (victim.side != null && victim.side != side && work[land.r][land.c] == Piece.EMPTY) {
                found = true
                work[mid.r][mid.c] = Piece.EMPTY
                val promoted = !piece.king && land.r == lastRow(side)
                if (promoted) {
                    // Проходить у дамки - хід закінчується
                    out.add(Move(path + land, captured + mid))
                } else {
                    collectJumps(land, piece, work, path + land, captured + mid, out)
                }
                work[mid.r][mid.c] = victim
            }
        }
        if (!found && captured.isNotEmpty()) out.add(Move(path, captured))
    }
}