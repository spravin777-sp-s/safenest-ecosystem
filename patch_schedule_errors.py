import os

base_dir = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent"

# 1. Fix FirestoreDataSource.kt
firestore_file = os.path.join(base_dir, "data", "remote", "FirestoreDataSource.kt")
with open(firestore_file, "r", encoding="utf-8") as f:
    content = f.read()

content = content.replace("val listener = firestore.collection(FirebaseConstants.COLLECTION_CHILDREN)", "val listener = firebase.firestore.collection(FirebaseConstants.COLLECTION_CHILDREN)")
content = content.replace("firestore.collection(FirebaseConstants.COLLECTION_CHILDREN)\n            .document(childId)", "firebase.firestore.collection(FirebaseConstants.COLLECTION_CHILDREN)\n            .document(childId)")

with open(firestore_file, "w", encoding="utf-8") as f:
    f.write(content)

# 2. Fix ScheduledMonitoringViewModel.kt
vm_file = os.path.join(base_dir, "presentation", "schedule", "ScheduledMonitoringViewModel.kt")
with open(vm_file, "r", encoding="utf-8") as f:
    vm_content = f.read()

vm_content = vm_content.replace("dataStore.activeChildId.collect", "dataStore.activeChildIdFlow.collect")

# The collect inside viewModelScope needs an inner launch to collect inner flow, or we just collect and within it we get the flow.
# It says: e: file:///.../ScheduledMonitoringViewModel.kt:29:63 Suspension functions can only be called within coroutine body.
# Wait, let's just rewrite the init block.
import re

new_init = """
    init {
        viewModelScope.launch {
            dataStore.activeChildIdFlow.collect { childId ->
                currentChildId = childId
                if (childId.isNotEmpty()) {
                    viewModelScope.launch {
                        firestore.getMonitoringSchedules(childId).collect {
                            _schedules.value = it
                        }
                    }
                }
            }
        }
    }
"""
vm_content = re.sub(r'init\s*\{[^}]*dataStore\.activeChildId[^}]*\}', new_init.strip(), vm_content, flags=re.DOTALL)
# wait, the regex might be tricky if it has nested braces.
# Let's do it manually.

vm_content = vm_content.replace("""
    init {
        viewModelScope.launch {
            dataStore.activeChildIdFlow.collect { childId ->
                currentChildId = childId
                if (childId.isNotEmpty()) {
                    firestore.getMonitoringSchedules(childId).collect {
                        _schedules.value = it
                    }
                }
            }
        }
    }
""", """
    init {
        viewModelScope.launch {
            dataStore.activeChildIdFlow.collect { childId ->
                currentChildId = childId
                if (childId.isNotEmpty()) {
                    viewModelScope.launch {
                        firestore.getMonitoringSchedules(childId).collect {
                            _schedules.value = it
                        }
                    }
                }
            }
        }
    }
""")

with open(vm_file, "w", encoding="utf-8") as f:
    f.write(vm_content)
