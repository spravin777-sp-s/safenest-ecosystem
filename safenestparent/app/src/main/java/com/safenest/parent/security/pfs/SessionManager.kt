package com.safenest.parent.security.pfs

import java.util.concurrent.ConcurrentHashMap

object SessionManager {
    private val sessions = ConcurrentHashMap<String, Session>()

    fun getOrCreateSession(childId: String): Session {
        return sessions.compute(childId) { _, existing ->
            if (existing != null && existing.isValid()) {
                existing
            } else {
                PerfectForwardSecrecy.createSession()
            }
        }!!
    }

    fun invalidateSession(childId: String) {
        sessions.remove(childId)
    }

    fun invalidateAllSessions() {
        sessions.clear()
    }

    fun rotateExpiredSessions() {
        val iterator = sessions.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (!entry.value.isValid()) {
                sessions[entry.key] = PerfectForwardSecrecy.rotateSessionKey(entry.value)
            }
        }
    }
}
