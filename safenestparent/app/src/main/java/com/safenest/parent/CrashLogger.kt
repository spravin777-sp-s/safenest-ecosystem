package com.safenest.parent

import android.content.Context
import android.content.Intent
import android.util.Log
import java.io.PrintWriter
import java.io.StringWriter

object CrashLogger {
    fun init(context: Context) {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            try {
                val sw = StringWriter()
                exception.printStackTrace(PrintWriter(sw))
                val log = "CRASH on thread ${thread.name}:\n$sw"
                Log.e("SafeNestCrash", log)
                
                val intent = Intent(context, CrashActivity::class.java).apply {
                    putExtra("crash_log", log)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                // Ignore
            }
            android.os.Process.killProcess(android.os.Process.myPid())
            System.exit(1)
        }
    }
}
