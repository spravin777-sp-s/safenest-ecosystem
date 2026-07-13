import os

base_dir = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent"
destinations_file = os.path.join(base_dir, "navigation", "SafeNestDestinations.kt")
navgraph_file = os.path.join(base_dir, "navigation", "SafeNestNavGraph.kt")

with open(destinations_file, "r", encoding="utf-8") as f:
    dest_content = f.read()

if "object ScheduledMonitoring : Screen(\"scheduled_monitoring\")" not in dest_content:
    # insert before the closing brace of sealed class Screen
    idx = dest_content.rfind("}")
    if idx != -1:
        new_route = "    object ScheduledMonitoring : Screen(\"scheduled_monitoring\")\n"
        dest_content = dest_content[:idx] + new_route + "}\n"
        with open(destinations_file, "w", encoding="utf-8") as f:
            f.write(dest_content)

with open(navgraph_file, "r", encoding="utf-8") as f:
    nav_content = f.read()

if "import com.safenest.parent.presentation.schedule.ScheduledMonitoringScreen" not in nav_content:
    nav_content = nav_content.replace(
        "import com.safenest.parent.presentation.stubs.ImplementedSchedulesScreen",
        "import com.safenest.parent.presentation.stubs.ImplementedSchedulesScreen\nimport com.safenest.parent.presentation.schedule.ScheduledMonitoringScreen"
    )

if "Screen.ScheduledMonitoring.route" not in nav_content:
    # We will just append it as another composable in the MainAppScreen navgraph.
    # Look for "Screen.Schedules.route ->" or just append inside NavHost
    search_str = "composable(Screen.Schedules.route) {"
    idx = nav_content.find(search_str)
    if idx != -1:
        new_composable = """
            composable(Screen.ScheduledMonitoring.route) {
                ScheduledMonitoringScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
"""
        nav_content = nav_content[:idx] + new_composable + "\n            " + nav_content[idx:]
        with open(navgraph_file, "w", encoding="utf-8") as f:
            f.write(nav_content)

print("Navigation updated.")
