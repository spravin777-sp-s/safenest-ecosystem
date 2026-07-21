package com.safenest.child.monitoring.clipboard

import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.ClipboardEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClipboardMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: SafeNestDatabase
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var listener: ClipboardManager.OnPrimaryClipChangedListener? = null

    fun start(childId: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        listener = ClipboardManager.OnPrimaryClipChangedListener {
            val text = clipboard.primaryClip?.getItemAt(0)?.text?.toString() ?: return@OnPrimaryClipChangedListener
            if (text.isBlank() || text.length > 5000) return@OnPrimaryClipChangedListener
            scope.launch {
                try {
                    val entity = ClipboardEntity(
                        childId = childId,
                        content = text,
                        sourceApp = "unknown",
                        isFlagged = text.length > 500,
                        timestamp = System.currentTimeMillis()
                    )
                    db.clipboardDao().insert(entity)
                    Log.d("ClipboardMonitor", "Captured clipboard entry (${text.length} chars)")
                } catch (e: Exception) {
                    Log.e("ClipboardMonitor", "Failed to save clipboard: ${e.message}")
                }
            }
        }
        clipboard.addPrimaryClipChangedListener(listener!!)
    }

    fun stop() {
        listener?.let {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.removePrimaryClipChangedListener(it)
            listener = null
        }
    }
}
