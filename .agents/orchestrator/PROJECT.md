# Project: SafeNest Ecosystem Phase 2

## Architecture
- **Data-Wiring**: Supabase Edge Functions (TypeScript/Deno), PostgreSQL migrations, RLS policies, FCM notification dispatchers, LiveKit token issuance, rate limiting, DB indexing.
- **Parent App**: Android Kotlin App (Jetpack Compose, ViewModel, Repository pattern, Room/SharedPrefs caching, Mapbox/Google Maps integration, state management).
- **Child App**: Android Kotlin App (Background Foreground Services, CameraX / Audio capture optimizations, memory footprint reduction, battery optimization, watchdog).
- **UI/UX System**: Material 3 / Material You design system, Jetpack Compose animations, shimmer skeleton loading, dark mode support, accessibility (content descriptions, min touch targets), consistent empty states across BOTH apps.

## Milestones
| # | Name | Scope | Dependencies | Status |
|---|------|-------|-------------|--------|
| 1 | Data-Wiring PM Track | Edge Functions, DB Indexes, Realtime channels, RLS & Rate limiting | none | DONE |
| 2 | Parent App PM Track | Parent UI State, Caching, Map optimizations, Offline resilience | none | DONE |
| 3 | Child App PM Track | Child Background Services, Camera capture, Memory & Battery | none | DONE |
| 4 | UI/UX PM Track | Micro-animations, Transitions, Accessibility, Empty states across BOTH apps | none | DONE |

## Interface Contracts
### Data-Wiring ↔ Mobile Apps
- Supabase REST / RPC endpoints for data querying with `orderBy` + cursor pagination + `limit`.
- FCM push payload format: `request-playback`, alert notifications.
- LiveKit room token generation endpoint: returns JWT token for LiveKit RTC connection without server-side egress/recording or custom encryption.
