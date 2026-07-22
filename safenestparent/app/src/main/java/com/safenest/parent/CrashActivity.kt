package com.safenest.parent

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val log = intent.getStringExtra("crash_log") ?: "Unknown crash"
        val tv = TextView(this).apply {
            text = log
            textSize = 12f
            setPadding(32, 32, 32, 32)
        }
        val sv = ScrollView(this).apply {
            addView(tv)
        }
        setContentView(sv)
    }
}
