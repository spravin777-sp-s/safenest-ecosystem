package com.safenest.child.schedule

import android.content.Context
import com.safenest.parent.data.repository.schedule.ScheduleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

object ScheduleChangeListener {
    private var job: Job? = null

    fun start(context: Context, childId: String, repo: ScheduleRepository) {
        job?.cancel()
        job = CoroutineScope(Dispatchers.IO).launch {
            repo.observeSchedules(childId).collect { schedules ->
                ScheduleManager.syncSchedules(context, childId, schedules)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
