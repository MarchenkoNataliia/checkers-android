package com.example.checkers.game

enum class Side {
    WHITE, BLACK;

    fun opposite(): Side = if (this == WHITE) BLACK else WHITE
}

enum class Piece(val side: Side?, val king: Boolean) {
    EMPTY(null, false),
    WHITE_MAN(Side.WHITE, false),
    WHITE_KING(Side.WHITE, true),
    BLACK_MAN(Side.BLACK, false),
    BLACK_KING(Side.BLACK, true);

    companion object {
        fun king(side: Side): Piece = if (side == Side.WHITE) WHITE_KING else BLACK_KING
    }
}

/** r - рядок (0 зверху), c - стовпець (0 зліва). */
data class Pos(val r: Int, val c: Int) {
    fun notation(): String = "${'a' + c}${8 - r}"
}

/** Один хід: шлях шашки (для взяття - кілька стрибків) і побиті шашки. */
data class Move(val path: List<Pos>, val captured: List<Pos>) {
    val from: Pos get() = path.first()
    val to: Pos get() = path.last()

    fun notation(): String =
        path.joinToString(if (captured.isEmpty()) "-" else ":") { it.notation() }
}