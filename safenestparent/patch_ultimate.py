import re

with open("app/src/main/java/com/safenest/parent/data/sync/UltimateSyncManager.kt", "r") as f:
    content = f.read()

# Fix the filter syntax and the race condition
content = content.replace("filter = \"child_id=eq.$childId\"", 'filter("child_id", io.github.jan.supabase.realtime.FilterOperator.EQ, childId)')

new_block = """
    val syncDeferred = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).async {
        statusFlow.first()
    }

    fcmDataSource.sendCommandToChild(
"""

content = content.replace("fcmDataSource.sendCommandToChild(", new_block)

wait_block_old = """
    try {
      kotlinx.coroutines.withTimeout(60_000L) {
        statusFlow.first { action ->
            true // wait for any insert from the child
        }
      }
    }
"""

wait_block_new = """
    try {
      kotlinx.coroutines.withTimeout(60_000L) {
        syncDeferred.await()
      }
    }
"""

content = content.replace(wait_block_old.strip(), wait_block_new.strip())

with open("app/src/main/java/com/safenest/parent/data/sync/UltimateSyncManager.kt", "w") as f:
    f.write(content)
