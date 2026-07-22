# Project: SafeNest Ecosystem 24-Hour Autonomous Continuous Improvement Protocol (MAXIMUM POTENTIAL)

## Architecture
- **Data-Wiring**: Supabase Edge Functions, SQL migrations, LiveKit token auth, FCM messaging, RLS policies (`/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`)
- **Parent App**: Android Kotlin App (`/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent`)
- **Child App**: Android Kotlin App (`/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child`)
- **UI/UX Optimization**: Material 3 / Material You dynamic theming, shimmer loading, error states, accessibility across BOTH Parent and Child apps.

## Milestones & Team Areas (Minimum 3 Improvements Per Area = 12 Total)

| # | Team Area | Target Improvements | Dependencies | Status |
|---|-----------|---------------------|--------------|--------|
| 1 | Data-Wiring PM | 1. RLS Policies & SQL Migrations<br>2. Rate Limiting Middleware & FCM `request-playback`<br>3. Edge Function deployment script & LiveKit token validation hardening | None | IN_PROGRESS |
| 2 | Parent App PM | 1. Offline Caching & Room Sync Repository<br>2. Network Connectivity & Exponential Backoff Retry Manager<br>3. Bounded DB pagination queries with `orderBy` + cursor + `limit` | None | IN_PROGRESS |
| 3 | Child App PM | 1. Smart Adaptive Battery Optimization Manager<br>2. LiveKit Reconnect & Heartbeat Keep-Alive Service<br>3. Service Event Buffer & Batching Sync Worker Optimization | None | IN_PROGRESS |
| 4 | UI/UX PM | 1. Material 3 Dynamic Palette, Typography & Dark Mode Consistency (Both Apps)<br>2. Shimmer Skeleton Loading & Error State Retry Views (Both Apps)<br>3. Accessibility (48dp touch targets, content descriptions) & Animated Dashboard Cards | None | IN_PROGRESS |
| 5 | Ecosystem Verification & Changelog | Anti-regression zero-violation scan, GitHub Actions CI push, and update `ECOSYSTEM_CHANGELOG.md` | M1, M2, M3, M4 | PLANNED |

## Interface Contracts & Anti-Regression Rules (CRITICAL - ZERO VIOLATIONS)
1. **NO live Firestore listeners** (`addSnapshotListener` or `addValueEventListener`).
2. **NO media uploads** to Firebase Storage or Cloudinary except profile photos/thumbnails.
3. **NO custom encryption** on top of LiveKit's transport encryption.
4. **NO global cert pinning** on non-backend domains.
5. **NO unbounded DB reads** without `orderBy` + cursor + `limit`.
6. **NO LiveKit server-side room recording/egress**.
7. **NO REMOVAL OF API KEYS, SECRETS, OR CREDENTIALS** (Secrets Circuit Breaker is DISABLED).
8. **NO LOCAL GRADLE BUILDS** (`./gradlew` anything is strictly forbidden due to thermal limits).

## Code Layout
- Data-Wiring: `supabase/functions/`, `supabase/migrations/`
- Parent App: `safenestparent/app/src/main/java/`
- Child App: `safenest-child/app/src/main/java/`
- UI/UX Parent: `safenestparent/app/src/main/java/com/safenest/parent/ui/`
- UI/UX Child: `safenest-child/app/src/main/java/com/safenest/child/ui/`
