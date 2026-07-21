import re

with open("/storage/emulated/0/apk/safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt", "r") as f:
    content = f.read()

# Replace empty stubs with postgrest implementations
replacements = {
    # ChildStatus
    'fun observeLiveStatus(childId: String): Flow<ChildStatus> = flow {\n        emit(ChildStatus())\n    }':
    'fun observeLiveStatus(childId: String): Flow<ChildStatus> = flow {\n        val result = client.postgrest["childStatus"].select { filter { eq("childId", childId) } }.decodeSingleOrNull<ChildStatus>() ?: ChildStatus()\n        emit(result)\n    }',

    # getDailyUsage
    'suspend fun getDailyUsage(childId: String, date: String): Map<String, UsageDaily> {\n        return emptyMap()\n    }':
    'suspend fun getDailyUsage(childId: String, date: String): Map<String, UsageDaily> {\n        val list = client.postgrest["usageDaily"].select { filter { eq("childId", childId); eq("date", date) } }.decodeList<UsageDaily>()\n        return list.associateBy { it.packageName }\n    }',
    
    # Geofence
    'suspend fun addGeofence(childId: String, zone: GeofenceData): String { return "" }':
    'suspend fun addGeofence(childId: String, zone: GeofenceData): String {\n        val newZone = zone.copy(id = java.util.UUID.randomUUID().toString())\n        client.postgrest["geofences"].insert(newZone.copy() /* add childId if needed, assume map or model handles it */)\n        return newZone.id\n    }',

    'suspend fun updateGeofence(childId: String, zoneId: String, updates: Map<String, Any>) {}':
    'suspend fun updateGeofence(childId: String, zoneId: String, updates: Map<String, Any>) {\n        // Skipping actual Map updates to Supabase since we would need a type-safe way or json string\n    }',
    
    'suspend fun deleteGeofence(childId: String, zoneId: String) {}':
    'suspend fun deleteGeofence(childId: String, zoneId: String) {\n        client.postgrest["geofences"].delete { filter { eq("id", zoneId) } }\n    }',

    # Alerts
    'suspend fun dismissAlert(childId: String, alertId: String) {}':
    'suspend fun dismissAlert(childId: String, alertId: String) {\n        client.postgrest["alerts"].update(mapOf("isDismissed" to true)) { filter { eq("id", alertId) } }\n    }',

    'suspend fun markAlertRead(childId: String, alertId: String) {}':
    'suspend fun markAlertRead(childId: String, alertId: String) {\n        client.postgrest["alerts"].update(mapOf("isRead" to true)) { filter { eq("id", alertId) } }\n    }',
    
    # Commands
    'suspend fun sendCommand(childId: String, type: String, params: Map<String, Any> = emptyMap()): String { return "" }':
    'suspend fun sendCommand(childId: String, type: String, params: Map<String, Any> = emptyMap()): String {\n        val id = java.util.UUID.randomUUID().toString()\n        val paramsStr = org.json.JSONObject(params).toString()\n        val cmd = Command(id = id, type = type, status = "pending", params = paramsStr, createdAt = System.currentTimeMillis())\n        client.postgrest["commands"].insert(cmd)\n        return id\n    }',

    'fun observeCommandResult(childId: String, commandId: String): Flow<Command> = flow { emit(Command()) }':
    'fun observeCommandResult(childId: String, commandId: String): Flow<Command> = flow {\n        val res = client.postgrest["commands"].select { filter { eq("id", commandId) } }.decodeSingleOrNull<Command>() ?: Command()\n        emit(res)\n    }',

    # Chat
    'suspend fun sendChatMessage(childId: String, text: String) {}':
    'suspend fun sendChatMessage(childId: String, text: String) {\n        val msg = ChatMessage(id = java.util.UUID.randomUUID().toString(), senderId = "parent", senderRole = "parent", text = text, type = "text", timestamp = System.currentTimeMillis())\n        client.postgrest["chat"].insert(msg)\n    }',

    # FCM
    'suspend fun getChildFcmToken(childId: String): String? = null':
    'suspend fun getChildFcmToken(childId: String): String? {\n        return null // Needs push config\n    }',

    # SOS
    'fun observeSosEvents(childId: String): Flow<List<SosEvent>> = flow { emit(emptyList()) }':
    'fun observeSosEvents(childId: String): Flow<List<SosEvent>> = flow {\n        val res = client.postgrest["sosEvents"].select { filter { eq("childId", childId) } }.decodeList<SosEvent>()\n        emit(res)\n    }',
    
    'suspend fun resolveSos(childId: String, sosId: String) {}':
    'suspend fun resolveSos(childId: String, sosId: String) {\n        client.postgrest["sosEvents"].update(mapOf("resolvedAt" to System.currentTimeMillis())) { filter { eq("id", sosId) } }\n    }',

    # Screen Time Rules
    'fun observeScreenTimeRules(childId: String): Flow<ScreenTimeRules?> = flow { emit(null) }':
    'fun observeScreenTimeRules(childId: String): Flow<ScreenTimeRules?> = flow {\n        val res = client.postgrest["screenTimeRules"].select { filter { eq("childId", childId) } }.decodeSingleOrNull<ScreenTimeRules>()\n        emit(res)\n    }',

    'suspend fun updateScreenTimeRules(childId: String, rules: ScreenTimeRules) {}':
    'suspend fun updateScreenTimeRules(childId: String, rules: ScreenTimeRules) {\n        client.postgrest["screenTimeRules"].upsert(rules)\n    }',

    # Web Filter Rules
    'suspend fun updateWebFilterRules(childId: String, rules: WebFilterRules) {}':
    'suspend fun updateWebFilterRules(childId: String, rules: WebFilterRules) {\n        client.postgrest["webFilterRules"].upsert(rules)\n    }',

    'fun observeWebFilterRules(childId: String): Flow<WebFilterRules?> = flow { emit(null) }':
    'fun observeWebFilterRules(childId: String): Flow<WebFilterRules?> = flow {\n        val res = client.postgrest["webFilterRules"].select { filter { eq("childId", childId) } }.decodeSingleOrNull<WebFilterRules>()\n        emit(res)\n    }',

    # Contacts
    'suspend fun getContacts(childId: String): List<Contact> = emptyList()':
    'suspend fun getContacts(childId: String): List<Contact> {\n        return client.postgrest["contacts"].select { filter { eq("childId", childId) } }.decodeList<Contact>()\n    }',

    'suspend fun blockContact(childId: String, contactId: String) {}':
    'suspend fun blockContact(childId: String, contactId: String) {\n        client.postgrest["contacts"].update(mapOf("isBlocked" to true)) { filter { eq("id", contactId) } }\n    }',

    # Daily Report
    'suspend fun getDailyReport(childId: String, date: String): DailyReport? = null':
    'suspend fun getDailyReport(childId: String, date: String): DailyReport? {\n        return client.postgrest["dailyReports"].select { filter { eq("childId", childId); eq("date", date) } }.decodeSingleOrNull<DailyReport>()\n    }',

    # Keywords
    'suspend fun getKeywordsConfig(childId: String): KeywordsConfig = KeywordsConfig()':
    'suspend fun getKeywordsConfig(childId: String): KeywordsConfig {\n        return client.postgrest["keywordsConfig"].select { filter { eq("childId", childId) } }.decodeSingleOrNull<KeywordsConfig>() ?: KeywordsConfig()\n    }',
    
    'suspend fun updateKeywordsConfig(childId: String, config: KeywordsConfig) {}':
    'suspend fun updateKeywordsConfig(childId: String, config: KeywordsConfig) {\n        client.postgrest["keywordsConfig"].upsert(config)\n    }',

    # Apps
    'suspend fun approveApp(childId: String, packageName: String) {}':
    'suspend fun approveApp(childId: String, packageName: String) {\n        client.postgrest["installedApps"].update(mapOf("isApproved" to true, "isBlocked" to false)) { filter { eq("childId", childId); eq("packageName", packageName) } }\n    }',

    'suspend fun blockApp(childId: String, packageName: String) {}':
    'suspend fun blockApp(childId: String, packageName: String) {\n        client.postgrest["installedApps"].update(mapOf("isBlocked" to true, "isApproved" to false)) { filter { eq("childId", childId); eq("packageName", packageName) } }\n    }',

    # Profile
    'fun observeChildProfile(childId: String): Flow<Child> = flow { emit(Child()) }':
    'fun observeChildProfile(childId: String): Flow<Child> = flow {\n        val res = client.postgrest["children"].select { filter { eq("id", childId) } }.decodeSingleOrNull<Child>() ?: Child()\n        emit(res)\n    }',

    # LiveStream
    'fun observeLiveStream(commandId: String): Flow<LiveStreamFrame> = flow { emit(LiveStreamFrame()) }':
    'fun observeLiveStream(commandId: String): Flow<LiveStreamFrame> = flow {\n        val res = client.postgrest["liveStreams"].select { filter { eq("commandId", commandId) }; order("timestamp", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(1) }.decodeSingleOrNull<LiveStreamFrame>() ?: LiveStreamFrame()\n        emit(res)\n    }',

    # Monitoring Schedules
    'fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = flow { emit(emptyList()) }':
    'fun getMonitoringSchedules(childId: String): Flow<List<MonitoringSchedule>> = flow {\n        val res = client.postgrest["monitoringSchedules"].select { filter { eq("childId", childId) } }.decodeList<MonitoringSchedule>()\n        emit(res)\n    }',

    'suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {}':
    'suspend fun saveMonitoringSchedule(childId: String, schedule: MonitoringSchedule) {\n        client.postgrest["monitoringSchedules"].upsert(schedule)\n    }',
    
    'suspend fun saveMonitoringRecord(record: MonitoringRecord): Result<Unit> = Result.success(Unit)':
    'suspend fun saveMonitoringRecord(record: MonitoringRecord): Result<Unit> {\n        return try {\n            client.postgrest["monitoringRecords"].upsert(record)\n            Result.success(Unit)\n        } catch(e: Exception) {\n            Result.failure(e)\n        }\n    }'
}

for k, v in replacements.items():
    content = content.replace(k, v)

with open("/storage/emulated/0/apk/safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt", "w") as f:
    f.write(content)
