# Worker Remediation 2 Context

- Target 1: Setup AAPT2 override in safenestparent and safenest-child so `./gradlew assembleDebug` succeeds in Termux environment.
- Target 2: Remediate hardcoded service_role superuser keys in `safenest-child/app/src/main/java/com/safenest/child/core/supabase/SupabaseManager.kt`.
- Target 3: Run `./gradlew assembleDebug` in both repositories and confirm exit code 0.
- Target 4: Execute anti-regression grep scans to confirm 0 violations.
- Target 5: Update `ECOSYSTEM_CHANGELOG.md` with all completed improvements across Data-Wiring, Parent App, and Child App.
