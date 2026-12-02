package com.example.checkers.game

import com.example.checkers.util.AppLogger

/** Стан однієї партії. Людина - білі (знизу), комп'ютер - чорні. */
class Game {
    var board: Board = Board.initial()
        private set
    var turn: Side = Side.WHITE
        private set
    var winner: Side? = null
        private set
    var isDraw: Boolean = false
        private set

    private var quietMoves = 0

    val isOver: Boolean get() = winner != null || isDraw

    fun legalMoves(): List<Move> = board.legalMoves(turn)

    fun play(m: Move) {
        val movedMan = !board[m.from].king
        board = board.apply(m)
        quietMoves = if (m.captured.isNotEmpty() || movedMan) 0 else quietMoves + 1

        val mover = turn
        turn = turn.opposite()
        AppLogger.i("$mover: ${m.notation()} (побито: ${m.captured.size})")

        if (board.legalMoves(turn).isEmpty()) {
            winner = mover
            AppLogger.i("Партію завершено, переможець: $mover")
        } else if (quietMoves >= 60) {
            isDraw = true
            AppLogger.i("Партію завершено внічию")
        }
    }
}

/** Проста пам'ять у процесі: партія переживає перезапуск Activity (зміна мови). */
object GameStore {
    var game: Game = Game()
    var level: Level = Level.NORMAL
    var aiBusy: Boolean = false
}