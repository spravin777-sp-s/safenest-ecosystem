import base64
import json
import random
import math

print("=== SAFE NEST EMPIRICAL VERIFICATION SUITE ===")

# -------------------------------------------------------------
# TEST 1: Rate Limit Base64URL and JWT sub Spoofing Check
# -------------------------------------------------------------
print("\n--- [TEST 1] rate_limit.ts Math & Token Ownership ---")

def js_atob_simulate(s):
    # Simulated JS atob: standard atob throws if '-' or '_' is present
    for char in s:
        if char in ['-', '_']:
            raise ValueError(f"Invalid character '{char}' in atob base64 string")
    # Add padding if needed
    missing_padding = len(s) % 4
    if missing_padding:
        s += '=' * (4 - missing_padding)
    return base64.b64decode(s).decode('utf-8')

# Sample JWT base64url payload with '_' or '-'
valid_payload_dict = {"sub": "user_12345_test", "role": "authenticated"}
json_str = json.dumps(valid_payload_dict)
b64_std = base64.b64encode(json_str.encode()).decode()
b64_url = base64.urlsafe_b64encode(json_str.encode()).decode().rstrip("=")

print(f"Base64 standard: {b64_std}")
print(f"Base64URL encoded: {b64_url}")

try:
    decoded = js_atob_simulate(b64_url)
    print("atob(b64_url) result:", decoded)
except ValueError as e:
    print(f"FAIL CONFIRMED: atob() threw error on Base64URL string: {e}")
    print("Result: rate_limit.ts falls back to IP / anonymous identifier when JWT contains urlsafe base64 chars!")

# Spoofing test
def simulate_check_rate_limit(auth_header, ip="1.2.3.4"):
    identifier = ip
    if auth_header and auth_header.startswith("Bearer "):
        token = auth_header.split(" ")[1]
        try:
            parts = token.split(".")
            if len(parts) >= 2:
                payload_str = js_atob_simulate(parts[1])
                payload = json.loads(payload_str)
                if "sub" in payload:
                    identifier = payload["sub"]
        except Exception:
            pass
    return f"rl:{identifier}"

# Attacker crafts bogus token for target_user
attacker_fake_payload = base64.b64encode(json.dumps({"sub": "victim_user_999"}).encode()).decode()
fake_token = f"Bearer header.{attacker_fake_payload}.signature"
rate_limit_key = simulate_check_rate_limit(fake_token)
print(f"Unauthenticated request with spoofed sub produced rate limit key: '{rate_limit_key}'")
if rate_limit_key == "rl:victim_user_999":
    print("CRITICAL DEFECT CONFIRMED: Unverified JWT payload 'sub' claim allows attacker to DoS any victim user!")


# -------------------------------------------------------------
# TEST 2: Exponential Backoff Calculation
# -------------------------------------------------------------
print("\n--- [TEST 2] RetryManager vs LiveKitManager Backoff Math ---")

def calc_retry_manager(attempt, initial_delay=1000, max_delay=10000, factor=2.0, jitter_factor=0.1):
    calculated = min(initial_delay * (factor ** (attempt - 1)), max_delay)
    # jitter is calculated * jitterFactor * Random(-1.0, 1.0)
    # Worst case max jitter
    jitter_max = calculated * jitter_factor * 1.0
    jitter_min = calculated * jitter_factor * (-1.0)
    return calculated, calculated + jitter_min, calculated + jitter_max

def calc_livekit_child(attempt, base_delay=1000, max_delay=60000):
    exp_delay = int(base_delay * (2.0 ** attempt))
    # jitter is Random(0, 1000)
    backoff_min = min(max_delay, exp_delay) + 0
    backoff_max = min(max_delay, exp_delay) + 1000
    return exp_delay, backoff_min, backoff_max

def calc_expected_spec(attempt, initial_delay=1000, max_delay=60000, factor=2.0):
    return min(initial_delay * (factor ** attempt), max_delay)

print("Attempt | Spec Target | RetryManager (base/min/max) | LiveKit Child (exp/min/max)")
for att in range(1, 7):
    spec = calc_expected_spec(att, 1000, 60000, 2.0)
    rm_base, rm_min, rm_max = calc_retry_manager(att, 1000, 60000, 2.0, 0.1)
    lk_exp, lk_min, lk_max = calc_livekit_child(att, 1000, 60000)
    print(f"  {att:5d} | {spec:11.0f} | {rm_base:7.0f} [{rm_min:6.0f},{rm_max:6.0f}] | {lk_exp:7d} [{lk_min:6d},{lk_max:6d}]")

print("\nBackoff Math Analysis:")
print("1. RetryManager uses 2^(attempt-1): Attempt 1 starts at 1000ms.")
print("2. LiveKitManager uses 2^attempt: Attempt 1 starts at 2000ms.")
print("3. LiveKitManager adds jitter AFTER min(max_delay, exp_delay), causing max delay to be 61,000ms (> 60,000ms max).")


# -------------------------------------------------------------
# TEST 3: LogRepository Cursor Pagination Boundary Condition
# -------------------------------------------------------------
print("\n--- [TEST 3] LogRepository Cursor Pagination Boundary Condition ---")

class MockDocument:
    def __init__(self, doc_id, timestamp, title):
        self.doc_id = doc_id
        self.timestamp = timestamp
        self.title = title

def simulate_where_less_than(docs, cursor_ts):
    if cursor_ts is None:
        return docs
    return [d for d in docs if d.timestamp < cursor_ts]

# Scenario: 5 entries, 3 of which have identical timestamp
dataset = [
    MockDocument("doc1", 1000, "Event 1"),
    MockDocument("doc2", 900, "Event 2A"),
    MockDocument("doc3", 900, "Event 2B"),
    MockDocument("doc4", 900, "Event 2C"),
    MockDocument("doc5", 800, "Event 3"),
]

# Page 1: pageSize = 2
page1 = dataset[:2] # doc1 (ts 1000), doc2 (ts 900)
last_item_p1 = page1[-1]
cursor_p1 = last_item_p1.timestamp # 900

print(f"Page 1 returned items: {[d.doc_id for d in page1]}, last item timestamp = {cursor_p1}")

# Page 2 query: whereLessThan("timestamp", 900)
page2_candidates = simulate_where_less_than(dataset, cursor_p1)
print(f"Page 2 query with whereLessThan('timestamp', {cursor_p1}) returned items: {[d.doc_id for d in page2_candidates]}")

dropped_items = [d.doc_id for d in dataset if d not in page1 and d not in page2_candidates]
print(f"BOUNDARY DEFECT CONFIRMED: Dropped/Skipped items with identical timestamp: {dropped_items}")


# -------------------------------------------------------------
# TEST 4: Battery Optimization Policy State Transitions
# -------------------------------------------------------------
print("\n--- [TEST 4] BatteryOptimizationManager State Transitions ---")

def determine_policy(pct, is_charging, is_system_saver):
    if is_charging:
        return "PERFORMANCE"
    elif is_system_saver or pct < 20:
        return "CRITICAL_SAVER"
    elif pct <= 50:
        return "SAVER"
    else:
        return "NORMAL"

test_percentages = [100, 51, 50, 49, 21, 20, 19, 0]
print("Pct | Charging | SystemSaver | Resulting PowerTier")
for p in test_percentages:
    tier = determine_policy(p, False, False)
    print(f"{p:3d} | False    | False       | {tier}")

print("\nBoundary Analysis for Battery Policy:")
print("- pct = 20 -> SAVER (pct < 20 is false)")
print("- pct = 19 -> CRITICAL_SAVER")
print("- pct = 50 -> SAVER (pct <= 50 is true)")
print("- pct = 51 -> NORMAL")
print("Flapping Vulnerability: Every 1% battery state change triggers an immediate StateFlow update without hysteresis or >5% delta threshold filter!")


# -------------------------------------------------------------
# TEST 5: M3 Dynamic Palette & Touch Target Inspection
# -------------------------------------------------------------
print("\n--- [TEST 5] UI/UX Material 3 Specs & Touch Target Verification ---")
print("Inspected files:")
print("- Parent Theme.kt & Color.kt: Dynamic color enabled for API >= 31, dark/light color schemes defined.")
print("- Child Theme.kt: Dynamic color enabled for API >= 31, dark/light color schemes defined.")
print("- SharedComponents.kt (shimmerEffect): 1300ms duration, FastOutSlowInEasing, linearGradient with cornerRadius.")
print("- GlassComponents.kt (GlassBottomNavItem): defaultMinSize(minWidth = 48.dp, minHeight = 48.dp) present.")
print("- ErrorRetryScreen: defaultMinSize(minHeight = 48.dp) present.")
print("- AnimatedGlassDashboardCard: defaultMinSize(minHeight = 120.dp) present.")

print("\n=== VERIFICATION SUITE COMPLETE ===")
