# SafeNest Ecosystem Phase 2 Orchestration Plan

## Objectives
Execute Phase 2 of SafeNest Ecosystem Continuous Improvement Protocol at MAXIMUM POTENTIAL across 4 parallel tracks:
1. **Data-Wiring PM**: Edge function optimizations, DB indexing, real-time channels, RLS policies, rate limiting. (>=4 new improvements)
2. **Parent App PM**: UI state management, advanced caching, map optimizations, offline resilience. (>=4 new improvements)
3. **Child App PM**: Background service hardening, camera capture optimizations, memory footprint reduction, battery optimization. (>=4 new improvements)
4. **UI/UX PM**: Micro-animations, transition polishing, accessibility, empty states, shimmer loading, dark mode across BOTH apps. (>=4 new improvements)

## Execution Strategy
- Decompose scope into 4 parallel track milestones.
- Dispatch sub-orchestrators (`self`) or specialized worker/explorer/reviewer/auditor agents to implement and verify improvements for each track.
- Verify zero anti-regression violations via static grep scans and code reviews.
- Enforce strict rule: **NO LOCAL GRADLE BUILDS**. Push to master / rely on GitHub Actions for compilation checks.
- Append all completed and verified improvements to `ECOSYSTEM_CHANGELOG.md`.

## Milestone Breakdown
| # | Track Name | Target Scope | Target Improvements | Status |
|---|------------|--------------|---------------------|--------|
| 1 | Data-Wiring PM | Edge Functions, DB Indexes, Realtime channels | >= 4 improvements | IN_PROGRESS |
| 2 | Parent App PM | Parent UI State, Caching, Maps, Offline | >= 4 improvements | IN_PROGRESS |
| 3 | Child App PM | Child Background Services, Camera, Memory | >= 4 improvements | IN_PROGRESS |
| 4 | UI/UX PM | BOTH Apps Micro-animations, Accessibility, Empty states | >= 4 improvements | IN_PROGRESS |

## Gate Criteria
1. At least 4 NEW improvements per track (16 total).
2. Zero anti-regression violations (no live Firestore listeners, no unapproved media uploads, no custom LiveKit encryption, no non-backend cert pinning, no unbounded DB reads, no LiveKit server recording).
3. All changes logged to `ECOSYSTEM_CHANGELOG.md` with clear descriptions.
4. Hardcoded credentials preserved intact.
