# Project: SafeNest Ecosystem 24-Hour Autonomous Continuous Improvement Protocol

## Architecture
- **Data-Wiring**: Supabase Edge Functions (TypeScript/Deno), PostgreSQL migrations, RLS policies, FCM notification dispatchers, LiveKit token issuance, rate limiting, DB indexing, Realtime channels.
- **Parent App**: Android Kotlin App (`safenestparent`) (Jetpack Compose, ViewModel, Repository pattern, Room/SharedPrefs caching, Mapbox/Google Maps integration, state management, offline sync queue).
- **Child App**: Android Kotlin App (`safenest-child`) (Background Foreground Services, CameraX / Audio capture optimizations, memory footprint reduction, battery optimization, watchdog, sync worker).
- **UI/UX System**: Material 3 / Material You design system, Jetpack Compose animations, shimmer skeleton loading, dark mode/light mode dynamic colors, micro-interactions, accessibility (content descriptions, min touch targets), consistent empty states across BOTH apps.

## Milestones
| # | Name | Scope | Dependencies | Status |
|---|------|-------|-------------|--------|
| 1 | Data-Wiring Track | Edge Functions, DB Indexes & Schemas, Realtime channels, Security & Deno middleware | none | IN_PROGRESS |
| 2 | Parent App Track | Parent UI State, Multi-Tier Caching, Map optimizations, Offline resilience | none | IN_PROGRESS |
| 3 | Child App Track | Background Services & Watchdog, Camera/Audio capture, Memory reduction, Battery monitoring | none | IN_PROGRESS |
| 4 | UI/UX Optimization Track | Material 3 theming, Shimmer skeleton loading, Dark mode dynamic colors, Micro-animations, Accessibility | none | IN_PROGRESS |

## Interface Contracts
### Data-Wiring ↔ Mobile Apps
- Supabase REST / RPC endpoints for data querying with `orderBy` + cursor pagination + `limit`.
- FCM push payload format: `request-playback`, alert notifications.
- LiveKit room token generation endpoint: returns JWT token for LiveKit RTC connection without server-side egress/recording or custom encryption.
- Shared Deno response standardizers, telemetry logging, and rolling-window rate limiters.
