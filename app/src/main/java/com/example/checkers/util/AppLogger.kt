package com.example.checkers.util

import android.util.Log
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * Налаштований Logger (java.util.logging) з обробником, що виводить записи в Logcat.
 * Перегляд: adb logcat -s Checkers
 */
object AppLogger {
    private const val TAG = "Checkers"

    private val logger: Logger = Logger.getLogger(TAG).apply {
        useParentHandlers = false
        level = Level.ALL
        addHandler(LogcatHandler())
    }

    fun d(msg: String) = logger.log(Level.FINE, msg)
    fun i(msg: String) = logger.log(Level.INFO, msg)
    fun w(msg: String) = logger.log(Level.WARNING, msg)
    fun e(msg: String, t: Throwable? = null) = logger.log(Level.SEVERE, msg, t)

    private class LogcatHandler : Handler() {
        override fun publish(record: LogRecord) {
            val text = record.message ?: return
            val level = record.level.intValue()
            when {
                level >= Level.SEVERE.intValue() -> Log.e(TAG, text, record.thrown)
                level >= Level.WARNING.intValue() -> Log.w(TAG, text)
                level >= Level.INFO.intValue() -> Log.i(TAG, text)
                else -> Log.d(TAG, text)
            }
        }

        override fun flush() = Unit
        override fun close() = Unit
    }
}