package com.safenest.child.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.safenest.parent.data.local.ParentDataStore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.safenest.parent.data.repository.schedule.ScheduleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ScheduleBootReceiver : BroadcastReceiver() {
    
    @Inject lateinit var repo: ScheduleRepository
    @Inject lateinit var dataStore: ParentDataStore

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val childId = dataStore.activeChildIdFlow.firstOrNull()
                if (!childId.isNullOrEmpty()) {
                    ScheduleChangeListener.start(context, childId, repo)
                }
            }
        }
    }
}
