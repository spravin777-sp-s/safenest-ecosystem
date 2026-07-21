package com.safenest.parent

import android.os.Environment
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

object CrashLogger {
    fun init() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            try {
                val sw = StringWriter()
                exception.printStackTrace(PrintWriter(sw))
                val logFile = File(Environment.getExternalStorageDirectory(), "crash.txt")
                logFile.writeText("CRASH on thread ${thread.name}:\n$sw")
            } catch (e: Exception) {
                // Ignore
            }
            defaultHandler?.uncaughtException(thread, exception)
        }
    }
}
