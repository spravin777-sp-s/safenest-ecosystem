# Original User Request

## 2026-07-22T06:46:25Z

Execute Phase 2 of the SafeNest Ecosystem Continuous Improvement Protocol at MAXIMUM POTENTIAL. The user has requested to continue improvements at max scale.

Working directory: /data/data/com.termux/files/home/safenest-ecosystem-local
Integrity mode: development

## Available Infrastructure (USE ALL OF THESE)
- **Supabase CLI** (`supabase` v2.109.1) — deploy Edge Functions, manage migrations, inspect DB
- **Firebase CLI** (`firebase`) — manage Firestore rules, deploy functions
- **Node.js** (v26.4.0) with `npx` — run scripts, tooling
- **GitHub MCP** — create PRs, manage issues, search code, push files directly
- **Google Drive MCP** — file management, uploads
- **Canva MCP** — design assets if needed
- **Stitch MCP** — UI design system generation

## 🚨 CRITICAL RULES
1. **NO LOCAL GRADLE BUILDS** — The device overheats. NEVER run `./gradlew` anything. All build verification is via GitHub Actions (auto-triggers on push to master).
2. **DO NOT REMOVE ANY API KEYS, SECRETS, OR CREDENTIALS** — This is a private test repo. All existing hardcoded keys stay. The secrets circuit breaker is DISABLED.
3. **Push to master and let GitHub Actions verify compilation.**

## Requirements

### R1. Four Parallel Teams
Run continuous improvement loops across:
1. **Data-Wiring PM** — Edge function optimizations, DB indexing, real-time channels.
2. **Parent App PM** — UI state management, advanced caching, map optimizations.
3. **Child App PM** — Background service hardening, camera capture optimizations, memory footprint reduction.
4. **UI/UX PM** — Micro-animations, transition polishing, accessibility, empty states, and overall premium feel across BOTH apps.

### R2. Anti-Regression Rules (NEVER violate)
- No `addSnapshotListener` / `addValueEventListener` / live Firestore listeners
- No video/audio uploads to Firebase Storage or Cloudinary (only profile photos/thumbnails to Cloudinary)
- No custom encryption on top of LiveKit's transport encryption
- No global cert pinning on non-backend domains
- No unbounded DB reads without `orderBy` + cursor + `limit`
- No LiveKit server-side room recording/egress

### R3. Continuous Logging
Every completed task appended to `ECOSYSTEM_CHANGELOG.md`. Do not skip logging.

## Acceptance Criteria
- [ ] At least 4 NEW advanced improvements per team area committed and logged. (16 total new improvements)
- [ ] Zero anti-regression violations.
- [ ] GitHub Actions builds succeed after pushes.
- [ ] UI/UX improvements visible in both Parent and Child apps
