package com.example.checkers

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.checkers.game.CheckersAi
import com.example.checkers.game.Game
import com.example.checkers.game.GameStore
import com.example.checkers.game.Move
import com.example.checkers.game.Pos
import com.example.checkers.game.Side
import com.example.checkers.ui.BoardView
import com.example.checkers.util.AppLogger
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var boardView: BoardView
    private lateinit var statusText: TextView
    private lateinit var scoreText: TextView
    private lateinit var levelButton: MaterialButton
    private lateinit var languageButton: MaterialButton

    private val handler = Handler(Looper.getMainLooper())
    private val game: Game get() = GameStore.game

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        AppLogger.i("MainActivity створено")

        boardView = findViewById(R.id.boardView)
        statusText = findViewById(R.id.statusText)
        scoreText = findViewById(R.id.scoreText)
        levelButton = findViewById(R.id.btnLevel)
        languageButton = findViewById(R.id.btnLanguage)

        boardView.onCellClick = ::onCellClick
        findViewById<MaterialButton>(R.id.btnNew).setOnClickListener { newGame() }
        levelButton.setOnClickListener { changeLevel() }
        languageButton.setOnClickListener { switchLanguage() }

        refresh()
        if (!game.isOver && game.turn == Side.BLACK && !GameStore.aiBusy) startAi()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun onCellClick(p: Pos) {
        if (game.isOver || game.turn != Side.WHITE || GameStore.aiBusy) return

        val moves = game.legalMoves()
        val selected = boardView.selected
        val move = selected?.let { s -> moves.firstOrNull { it.from == s && it.to == p } }

        when {
            move != null -> playHuman(move)
            moves.any { it.from == p } -> {
                boardView.selected = p
                boardView.targets = moves.filter { it.from == p }.map { it.to }.toSet()
                boardView.invalidate()
                AppLogger.d("Вибрано шашку ${p.notation()}")
            }
            else -> {
                clearSelection()
                boardView.invalidate()
            }
        }
    }

    private fun playHuman(move: Move) {
        game.play(move)
        boardView.lastMove = move
        clearSelection()
        refresh()
        if (!game.isOver) startAi()
    }

    private fun startAi() {
        GameStore.aiBusy = true
        refresh()
        val snapshot = game.board
        val depth = GameStore.level.depth

        Thread {
            val t0 = SystemClock.elapsedRealtime()
            val move = CheckersAi.bestMove(snapshot, Side.BLACK, depth)
            val pause = (600 - (SystemClock.elapsedRealtime() - t0)).coerceAtLeast(0)
            handler.postDelayed({
                GameStore.aiBusy = false
                if (move != null) {
                    game.play(move)
                    boardView.lastMove = move
                }
                refresh()
            }, pause)
        }.start()
    }

    private fun newGame() {
        if (GameStore.aiBusy) return
        GameStore.game = Game()
        boardView.lastMove = null
        clearSelection()
        AppLogger.i("Нова гра, рівень ${GameStore.level}")
        refresh()
    }

    private fun changeLevel() {
        if (GameStore.aiBusy) return
        GameStore.level = GameStore.level.next()
        AppLogger.i("Рівень складності: ${GameStore.level}")
        refresh()
    }

    private fun switchLanguage() {
        val current = resources.configuration.locales[0].language
        val next = if (current == "uk") "en" else "uk"
        AppLogger.i("Зміна мови: $current -> $next")
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }

    private fun clearSelection() {
        boardView.selected = null
        boardView.targets = emptySet()
    }

    private fun refresh() {
        boardView.board = game.board
        boardView.movable =
            if (!game.isOver && game.turn == Side.WHITE && !GameStore.aiBusy)
                game.legalMoves().map { it.from }.toSet()
            else emptySet()
        boardView.invalidate()

        statusText.text = getString(
            when {
                game.winner == Side.WHITE -> R.string.status_win
                game.winner == Side.BLACK -> R.string.status_lose
                game.isDraw -> R.string.status_draw
                GameStore.aiBusy -> R.string.status_thinking
                else -> R.string.status_your_turn
            }
        )
        scoreText.text = getString(
            R.string.score, game.board.count(Side.WHITE), game.board.count(Side.BLACK)
        )
        levelButton.text = getString(R.string.btn_level, getString(GameStore.level.labelRes))
        languageButton.isEnabled = !GameStore.aiBusy
    }
}