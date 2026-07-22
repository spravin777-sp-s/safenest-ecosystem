# Context Summary

## Phase 2 SafeNest Ecosystem Continuous Improvement Protocol

### Key Constraints & Mandates
1. **4 Parallel Tracks**:
   - Data-Wiring PM: Edge Functions, DB indexing, Realtime channels, RLS/migrations, rate limiting.
   - Parent App PM: UI State management, advanced caching, map optimizations, offline handling.
   - Child App PM: Background service hardening, camera capture optimizations, memory footprint reduction, battery optimization.
   - UI/UX PM: Micro-animations, transition polishing, accessibility, empty states, shimmer loading across BOTH apps.
2. **Requirements**:
   - Minimum 4 NEW improvements per team track (16 total).
   - All improvements committed and logged to `ECOSYSTEM_CHANGELOG.md`.
   - ZERO anti-regression violations (no live Firestore listeners, no video/audio upload to Firebase Storage/Cloudinary, no custom LiveKit encryption, no global cert pinning on non-backend domains, no unbounded DB reads without orderBy+cursor+limit, no LiveKit server recording).
   - NO LOCAL GRADLE BUILDS! Never run `./gradlew` commands.
   - Hardcoded API keys/secrets stay intact.

### File Index
- Workspace Root: `/data/data/com.termux/files/home/safenest-ecosystem-local`
- Ecosystem Changelog: `/data/data/com.termux/files/home/safenest-ecosystem-local/ECOSYSTEM_CHANGELOG.md`
- Project Orchestrator metadata: `/data/data/com.termux/files/home/safenest-ecosystem-local/.agents/orchestrator/`
