import os
import datetime

filepath = "/data/data/com.termux/files/home/safenest-ecosystem-local/ECOSYSTEM_CHANGELOG.md"
with open(filepath, 'a') as f:
    ts = datetime.datetime.utcnow().strftime('%Y-%m-%dT%H:%M:%SZ')
    f.write(f"| {ts} | Data-Wiring PM | feature/dw-001 | Supabase limit audit and drive-upload-token stub | PASS |\n")
