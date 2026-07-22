# Project: SafeNest Ecosystem Continuous Improvement Protocol

## Architecture
- **Data-Wiring**: Supabase Edge Functions & SQL schemas (`/data/data/com.termux/files/home/safenest-ecosystem-local/supabase`)
- **Parent App**: Android Kotlin App (`/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent`)
- **Child App**: Android Kotlin App (`/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child`)

## Milestones
| # | Name | Scope | Dependencies | Status |
|---|------|-------|-------------|--------|
| 1 | Data-Wiring Improvement | Supabase edge functions / SQL schema | None | PLANNED |
| 2 | Parent App Improvement | `safenestparent` Kotlin codebase | None | PLANNED |
| 3 | Child App Improvement | `safenest-child` Kotlin codebase | None | PLANNED |
| 4 | Ecosystem Verification & Changelog | Gradle build both apps, anti-regression grep, update `ECOSYSTEM_CHANGELOG.md` | M1, M2, M3 | PLANNED |

## Interface Contracts
- Anti-regression rules must be respected across all modules:
  1. No live Firestore listeners (`addSnapshotListener` or similar)
  2. No unapproved media uploads
  3. No secondary media encryption
  4. No hardcoded credentials (note: Secrets Circuit Breaker is disabled)

## Code Layout
- Data-Wiring: `supabase/functions/`, `supabase/migrations/`
- Parent App: `safenestparent/app/src/main/java/`
- Child App: `safenest-child/app/src/main/java/`
