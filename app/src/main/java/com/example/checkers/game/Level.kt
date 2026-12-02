package com.example.checkers.game

import com.example.checkers.R

enum class Level(val depth: Int, val labelRes: Int) {
    EASY(2, R.string.level_easy),
    NORMAL(4, R.string.level_normal),
    HARD(6, R.string.level_hard);

    fun next(): Level = values()[(ordinal + 1) % values().size]
}