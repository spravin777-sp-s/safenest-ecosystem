# 🛡️ SafeNest Parent App — Ultimate Upgrade Prompt
### KidsGuard Pro-Inspired Design | Native Android Kotlin | Real Firebase | All Features Working

---

## PASTE THIS ENTIRE PROMPT TO GEMINI CLI

```
You are the world's most elite Android Kotlin engineer and UI/UX designer.
You have built production parental control apps used by millions of parents.

YOUR MISSION:
Upgrade the existing SafeNest parent app into a world-class, production-ready
native Android application that matches AND EXCEEDS KidsGuard Pro in every
dimension — design, features, performance, and data depth.

RESEARCH — KIDSGUARD PRO DESIGN ANALYSIS:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

KidsGuard Pro uses:
- LEFT SIDEBAR NAVIGATION (collapsible drawer, not bottom tabs)
- Dark teal/green primary color (#00B4AC or similar)
- White background with light grey cards
- Left sidebar has categorized menu sections
- Dashboard shows quick overview cards at top
- Each feature has its own dedicated full page
- Data shown in clean table/list format
- Map takes full width when in location view
- Screenshots shown in grid gallery style
- Chat logs shown as bubble conversations
- All data paginated and filterable
- Real-time sync indicator showing last updated time
- Child device status badge (online/offline) always visible

OUR DESIGN — SAME LAYOUT, BETTER EXECUTION:
- Left sidebar drawer (matches KidsGuard Pro layout)
- Our color: Deep navy #0D1117 + Electric blue #238636
- Dark mode first (KidsGuard is light — we go dark = premium feel)
- Same categorized sidebar menu structure
- Better charts and visualizations
- Real Firebase data everywhere
- Faster, smoother, native Android

ABSOLUTE RULES:
━━━━━━━━━━━━━━━
1. Native Android Kotlin ONLY — no React Native, no Flutter
2. Jetpack Compose for ALL UI
3. Real Firebase data — ZERO hardcoded/demo data anywhere
4. Left sidebar navigation (like KidsGuard Pro)
5. Every screen pulls from Firebase in real-time
6. Maps: OSMDroid (free, no API key)
7. Charts: MPAndroidChart (free)
8. ZERO paid APIs
9. Every feature actually works end-to-end
10. Complete code — no TODOs, no placeholders

══════════════════════════════════════════════════════════════════
SECTION 1: DESIGN SYSTEM
══════════════════════════════════════════════════════════════════

COLORS (Dark Theme — Our Signature):
  Background:       #0D1117  (GitHub dark — premium feel)
  Surface:          #161B22  (card background)
  Surface 2:        #21262D  (elevated card)
  Surface 3:        #30363D  (input/chip background)
  Border:           #30363D
  Primary:          #238636  (GitHub green — safe/active)
  Primary Variant:  #2EA043
  Accent Blue:      #1F6FEB  (links, interactive)
  Accent Teal:      #00B4AC  (KidsGuard-inspired teal)
  Success:          #3FB950  (green)
  Warning:          #D29922  (amber)
  Danger:           #F85149  (red)
  Critical:         #FF7B72  (bright red)
  Purple:           #BC8CFF  (AI/insights)
  Text Primary:     #E6EDF3
  Text Secondary:   #8B949E
  Text Muted:       #484F58
  Sidebar BG:       #010409  (near black)
  Sidebar Active:   #161B22
  Sidebar Text:     #CDD9E5
  Online Green:     #3FB950
  Offline Grey:     #484F58

TYPOGRAPHY:
  Use Roboto (system default on Android)
  Display:  Roboto Bold 28sp
  Title:    Roboto Medium 20sp
  Heading:  Roboto Medium 16sp
  Body:     Roboto Regular 14sp
  Caption:  Roboto Regular 12sp
  Mono:     Roboto Mono 12sp (timestamps, data values, numbers)
  Data:     Roboto Bold 24sp (big numbers on stat cards)

SPACING: 4dp base grid
  xs=4dp, sm=8dp, md=12dp, lg=16dp, xl=24dp, xxl=32dp, xxxl=48dp

CORNER RADIUS:
  Small: 4dp (chips, badges)
  Medium: 8dp (cards, list items)
  Large: 12dp (bottom sheets, dialogs)
  Pill: 100dp (status badges, buttons)

SIDEBAR DIMENSIONS:
  Width: 280dp
  Item height: 48dp
  Icon size: 20dp
  Indent: 16dp left padding
  Section header: 12dp text, uppercase, muted color

══════════════════════════════════════════════════════════════════
SECTION 2: NAVIGATION ARCHITECTURE
══════════════════════════════════════════════════════════════════

LAYOUT PATTERN (KidsGuard Pro style):
  ┌─────────────────────────────────────────────────────────┐
  │  TOP APP BAR                                            │
  │  ☰ [Child Name] ● Online  |  🔔 Alerts  |  ⟳ Syncing  │
  ├──────────┬──────────────────────────────────────────────┤
  │          │                                              │
  │ SIDEBAR  │           MAIN CONTENT AREA                 │
  │  280dp   │                                             │
  │          │   (changes based on selected menu item)     │
  │ [menu]   │                                             │
  │          │                                             │
  └──────────┴──────────────────────────────────────────────┘

On phones: sidebar is a drawer (swipe from left or hamburger)
On tablets: sidebar is persistent (always visible)

SIDEBAR MENU STRUCTURE (exact KidsGuard Pro categories):

  ── OVERVIEW ──
  📊 Dashboard
  📱 Phone Activities

  ── BASIC INFO ──
  📞 Calls
  💬 SMS Messages
  📧 Emails
  📅 Calendar
  👥 Contacts
  📸 Photos & Videos
  🔗 Installed Apps

  ── SOCIAL APPS ──
  🟢 WhatsApp
  📷 Instagram
  ✈️ Telegram
  👻 Snapchat
  🎵 TikTok
  💬 Discord
  📘 Facebook
  🐦 Twitter/X
  🎮 ShareChat
  🎯 Moj

  ── BROWSER ──
  🌐 Browser History
  🔍 Search History
  🚫 Blocked Sites

  ── LOCATION ──
  📍 Real-time Location
  📌 Location History
  🗺️ Geofences

  ── SCREEN TIME ──
  ⏱️ App Usage
  📊 Usage Report
  🔒 App Limits
  🌙 Schedules

  ── REMOTE CONTROL ──
  📸 Screenshot
  🎥 Screen Recording
  📷 Camera
  🎤 Ambient Recording
  🔒 Lock Device
  💬 Send Alert

  ── ALERTS ──
  🔔 All Alerts
  ⚠️ Keyword Alerts
  🔑 Keyword Manager

  ── REPORTS ──
  📋 Daily Report
  📈 Weekly Report
  📉 Activity Log

  ── DEVICE ──
  📱 Device Info
  🔋 Battery History
  📡 Network Log
  ⚙️ Installed Apps Log

  ── FAMILY ──
  💬 Family Chat
  🆘 SOS Center
  👨‍👩‍👧 Child Profile

IMPLEMENTATION:
  NavigationDrawer composable (Material3)
  Each menu item: NavigationDrawerItem
  Sections separated by HorizontalDivider + section headers
  Active item: filled container with primary color
  All items navigate to their dedicated screen
  Current route highlighted in sidebar

══════════════════════════════════════════════════════════════════
SECTION 3: COMPLETE SCREEN SPECIFICATIONS
══════════════════════════════════════════════════════════════════

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 1: DASHBOARD (Home)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Data sources: Firestore + Realtime DB

TOP STATUS CARD (full width, gradient border):
  Left: Child avatar (emoji, 48dp circle, colored bg)
  Center:
    Child name (Title style)
    Status pill: 🟢 Online / ⚫ Offline (from Realtime DB)
    "Last seen: 2 min ago" (from status/lastSeen)
    Device: "[Model] · Android [version]"
  Right:
    Battery: [icon] 67% (from status/batteryLevel)
    Network: WiFi icon + network name
  Bottom row:
    📍 Current location address (reverse geocoded from lat/lng)
    ⏱ Screen time today: "3h 24m"
    [View Live Map] button

QUICK STATS ROW (2x2 grid of cards):
  Each card: icon + big number + label + tap → navigate to feature
  Card 1: Messages today (from messages count)
  Card 2: Calls today (from calls count)
  Card 3: Apps used (from usageDaily count)
  Card 4: Alerts unread (from alerts count where isRead=false)

TODAY'S TIMELINE:
  Section header: "Today's Activity" + timestamp
  Infinite scroll list
  Each entry: colored left border + icon + text + time (Roboto Mono)
  Events merged from: appSessions + messages + locations + alerts
  Sorted by timestamp descending
  Pull to refresh triggers Firebase re-fetch
  Empty state: shield icon + "No activity yet today"

RECENT ALERTS PREVIEW:
  Show last 3 unread alerts as cards
  [View All Alerts] button
  Each card: severity color + title + time + dismiss button

DATA FETCHING:
  val statusFlow = realtimeDb.getReference("status/$childId").asFlow()
  val todayMessages = firestore.childCollection("messages")
    .whereGreaterThan("timestamp", startOfDay).count()
  val unreadAlerts = firestore.childCollection("alerts")
    .whereEqualTo("isRead", false).asFlow()
  Combine all flows into DashboardState

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 2: PHONE ACTIVITIES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Master activity log — EVERY event in one place.

FILTER BAR:
  ChipGroup: All | Apps | Messages | Calls | Location | Web | Alerts
  Date picker (Today/Yesterday/7D/30D/Custom)
  Search bar (search across all events)

MASTER LOG TABLE:
  Infinite scroll, paginated (50 per page)
  Each row:
    Left: category color dot
    Icon: event type icon (colored)
    Title: event description
    Subtitle: app/source + detail
    Right: timestamp (Roboto Mono, 11sp)
  Long press: copy event text
  Swipe left: mark read / flag

DATA: Query Firestore multiple collections, merge + sort client-side
  Paginate with startAfter() for performance

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 3: CALLS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Query: children/{childId}/calls

TOP SUMMARY:
  Total calls today: X | Incoming: X | Outgoing: X | Missed: X
  Total duration today: Xh Xm

FILTER TABS:
  All | Incoming | Outgoing | Missed | Unknown

CALL LOG LIST:
  Each item:
    Left: direction icon (colored arrow)
    Contact name (bold) or number if unknown
    Unknown badge (amber) if not in contacts
    App icon (phone/whatsapp/telegram)
    Right: duration (Roboto Mono) + timestamp
  Tap: Call detail bottom sheet:
    Full timestamp (date + time)
    Duration in minutes:seconds
    Contact info + call history with this number
    [Block Number] button
  Swipe left: [Flag] [Block]

CALL STATS CHART:
  7-day bar chart: calls per day
  Stacked: incoming (green) + outgoing (blue) + missed (red)
  Built with MPAndroidChart BarChart

DATA:
  firestore.childCollection("calls")
    .orderBy("startTime", DESC)
    .limit(50)
    .asFlow()

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 4: SMS MESSAGES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Query: messages where platform=="sms"

GROUPED BY CONTACT:
  Each group header: contact avatar + name + message count + last time
  Expand: show all messages with this contact
  Messages shown as chat bubbles (sent=right, received=left)
  AI flags shown as colored badges on bubble
  Tap bubble: copy text

SEARCH: search across all SMS content
FILTER: All | Sent | Received | Flagged | Unknown contacts

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 5: SOCIAL APPS (One per app)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Build identical screen for each app:
WhatsApp, Instagram, Telegram, Snapchat, TikTok,
Discord, Facebook, Twitter, ShareChat, Moj

Each social app screen:
  Header: app icon + app name + message count
  Filter: All | Sent | Received | Media | Flagged
  Search bar
  Contact list (grouped by contact, same as SMS screen)
  Each conversation shows chat bubbles
  Media messages: thumbnail grid
  AI flag badges on flagged messages
  [Block Contact] on each contact

Query: messages where platform == [appName]

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 6: BROWSER HISTORY
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Query: children/{childId}/webHistory

STATS ROW:
  Sites today: X | Blocked: X | Hours browsed: X

FILTER:
  All | Chrome | Firefox | Blocked | Flagged | By Category

SITE LIST (sorted by last visit desc):
  Each row:
    Favicon (load from Google favicon API: free)
    Domain name (bold)
    Page title (truncated)
    Category badge (Social/Entertainment/Adult/etc)
    Blocked badge (red) if isBlocked=true
    Visit count + total time
    Last visit timestamp (Roboto Mono)
  Tap: site detail
    Full URL
    All visits list (date+time+duration each)
    [Block This Site] button
  Swipe left: [Block] [Flag]

TOP SITES BAR CHART:
  MPAndroidChart HorizontalBarChart
  Top 10 sites by time spent
  Green = safe, Red = blocked

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 7: SEARCH HISTORY
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Query: children/{childId}/searches

PLATFORM FILTER TABS:
  All | Google | YouTube | Instagram | TikTok

SEARCH LOG LIST:
  Each row:
    Search icon (colored per platform)
    Platform badge
    Search query text (main)
    Flagged badge (amber) if isFlagged=true
    Timestamp (Roboto Mono, right)
  Flagged rows: amber left border
  Tap: see context + option to add to keyword list

WORD CLOUD (bottom section):
  Top 30 search terms displayed as text tags
  Size proportional to frequency
  Color: green=safe, amber=flagged, red=blocked-keyword
  Tap any word: filter list to that word
  Build with Canvas composable (no library needed)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 8: PHOTOS & VIDEOS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Query: children/{childId}/media

TABS: Photos | Videos | Audio | Screenshots | Screen Recordings

PHOTO GRID (3 columns):
  Each cell: thumbnail + timestamp overlay
  Flagged: red corner triangle badge
  Tap: full screen photo viewer
    Swipe left/right to navigate
    Bottom sheet: file info (size, date, source app, AI scan result)
    [Download] [Delete Remote] [Flag] buttons
  Coil for image loading from Firebase Storage URL

VIDEO LIST:
  Thumbnail + play button + duration badge + date
  Tap: ExoPlayer inline video player
  Download option

AUDIO LIST:
  Waveform visualization (animated bars)
  Play/pause button
  Duration + source (ambient/sos/other)
  MediaPlayer for playback

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 9: REAL-TIME LOCATION
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

FULL SCREEN OSMDroid MAP:
  Child pin: custom marker (avatar in circle, pulsing animation)
  Location trail: last 4 hours as colored polyline
  Speed-colored trail: green=walking, amber=cycling, red=vehicle
  Geofence circles: colored per zone type
  Tap any geofence: zone info popup

FLOATING STATUS CARD (bottom, draggable):
  ● Online/Offline status
  📍 Current address (Nominatim geocoded)
  Coordinates (Roboto Mono)
  Updated: X seconds ago
  Speed: walking/vehicle + speed value
  Network: WiFi name or carrier
  [📍 Center on Child] [➕ Add Geofence] buttons

LIVE UPDATE:
  Realtime DB listener on status/{childId}/latitude + longitude
  Map animates to new position on each update
  Update badge counts down: "Updated 5s ago" → "Updated 6s ago"

Implements:
  fun observeChildLocation(): Flow<LatLng>
    = database.getReference("status/$childId").asFlow()
        .map { LatLng(it.child("latitude").value, it.child("longitude").value) }

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 10: LOCATION HISTORY
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

DATE SELECTOR:
  Horizontal scrollable date chips: Today | Yesterday | [dates]
  Calendar dialog for date range

MAP + BOTTOM SHEET COMBINED:
  Map shows route for selected day
  [▶ Play Route] button: animates marker along path chronologically

STOPS LIST (below or in bottom sheet):
  Each stop detected (stationary >5 min):
    Place address
    Arrived + left timestamps
    Duration at this place
    Zone badge if matched a geofence
    Map centers on tap

DAILY STATS:
  Total distance: X.X km
  Places visited: X
  Time at home: Xh Xm
  Time at school: Xh Xm

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 11: GEOFENCE MANAGER
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

ZONES LIST:
  Each zone card:
    Colored dot + zone name + type badge
    Radius: X meters
    Alert: Enter/Exit/Both
    Active toggle switch
    [Edit] [Delete] buttons
    Tap: highlight zone on map

[+ Add Zone] FAB:
  Dialog steps:
  1. Search address OR tap map to place pin
  2. Drag slider to set radius (50m–5km)
     Show circle preview on map updating live
  3. Fill details: name, type, color, alert settings
  4. Save → write to children/{childId}/geofences

GEOFENCE MAP:
  OSMDroid map showing all zones as circles
  Color coded: green=home, blue=school, red=danger, purple=custom

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 12: APP USAGE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

DATE SELECTOR: Today | Week | Month

TOTAL SCREEN TIME:
  Large number: "4h 24m" (Display Bold 32sp)
  Progress ring (Canvas composable): used/limit
  Trend: "↑ 23 min more than yesterday"

24-HOUR BAR CHART (MPAndroidChart BarChart):
  X-axis: hours 0-23
  Y-axis: minutes
  Bars: height = minutes used that hour
  Bar color: dominant app color that hour
  Tap bar: tooltip showing apps used that hour
  setOnChartValueSelectedListener for tap handling

APP LIST (sorted by time desc):
  Each row:
    App icon (48dp, loaded from Firebase Storage URL)
    App name + category
    Full-width progress bar behind row (% of total, 8% opacity)
    Time used (Roboto Mono, bold)
    Sessions count
    Trend arrow (↑↓)
  Tap → App Detail Screen

APP DETAIL SCREEN:
  App icon + name header
  Stats row: Today | Sessions | Avg session | Longest
  7-day bar chart for this app
  SESSION LOG (all sessions listed):
    Each: start time → end time · duration
    Sorted by newest first
    Paginated (load 50 at a time)
  USAGE HEATMAP 7×24 (Canvas composable):
    7 rows = days of week
    24 cols = hours
    Cell color intensity = usage amount
    Tap cell: tooltip "Tuesday 3PM — 34 min"
  LIMIT CONTROLS:
    Daily limit toggle + time picker
    Block during school toggle
    Block during bedtime toggle
    [Block App Now] toggle

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 13: APP LIMITS & SCHEDULES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

DAILY LIMIT:
  Slider: 0–12 hours (30-min steps)
  Shows current value: "5 hours per day"
  Per-day overrides: expand to set Mon–Sun individually

APP-SPECIFIC LIMITS:
  List of installed apps from Firebase
  Each row: app icon + name + time limit + usage today
  Tap to edit limit: dialog with time picker
  Progress bar showing today's usage vs limit

BEDTIME SCHEDULE:
  Toggle: Enable bedtime
  Start time picker + End time picker
  Days of week selector (tap each day)
  Allowed apps during bedtime (multi-select)

SCHOOL SCHEDULE:
  Toggle: Enable school mode
  Time range + days of week
  Allowed apps during school (whitelist)

All changes write to:
  children/{childId}/rules/screenTime
  Then send FCM command "updateRules" to child

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 14: ALERTS CENTER
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

HEADER STATS:
  🔴 Critical: X | 🟡 Warning: X | 🔵 Info: X
  Resolved today: X

FILTER TABS: All | Critical | Warning | Info | Resolved

ALERT LIST (realtime, sorted: critical first then newest):
  Each card:
    Left border: color by severity (red/amber/blue)
    Top: severity badge + alert type + timestamp (Roboto Mono)
    Title (bold): alert title
    Description: 2 lines, truncated
    Source app icon + name
    Bottom action row: [View] [Dismiss] [Block]
  Swipe left: Dismiss
  Swipe right: Mark Critical
  Tap: Alert Detail Screen

ALERT DETAIL SCREEN:
  Full description
  Source data (message content, URL, or location)
  Context timeline (events 10 min before + after)
  Action buttons:
    Block Contact (if message alert)
    Block Site (if web alert)
    View Full Conversation
    Dismiss Alert
  Related events section

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 15: KEYWORD MANAGER
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

PRESET PACKS (toggleable):
  🔴 Self-harm (23 terms) — always on
  🔴 Grooming (15 terms) — always on
  🟡 Drugs & alcohol (38 terms)
  🟡 Bullying (34 terms)
  🟡 Violence (29 terms)
  🟡 Adult content (47 terms)
  🔵 Location sharing (12 terms)

CUSTOM KEYWORDS:
  List with delete button on each
  [+ Add Keyword] input at bottom
  Each keyword: severity selector (Critical/Warning/Info)

KEYWORD HIT LOG:
  Recent hits list: keyword + app + contact + time
  30-day frequency bar chart (MPAndroidChart)

All changes write to:
  children/{childId}/rules/keywords
  Then FCM command "updateRules"

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 16: REMOTE CONTROLS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

DEVICE STATUS BAR:
  Online/Offline | Battery% | Last sync | Storage used

COMMAND CARDS (2-column grid):

  📸 SCREENSHOT:
    [Capture Now] button
    Loading: CircularProgressIndicator
    On result: show image immediately using Coil
    Gallery: last 10 screenshots in horizontal scroll
    Timestamp on each capture

  🎥 SCREEN RECORDING:
    Duration selector: 30s | 1m | 3m | 5m
    [Start Recording] button
    Status: "Recording 1:23..." with progress
    Recordings list: thumbnail + duration + date + play

  📷 CAMERA SNAPSHOT:
    Front/Back toggle (Segmented button)
    [Capture Photo] button
    Result: photo shown immediately
    Gallery: last 10 photos

  🎤 AMBIENT LISTEN:
    Duration: 30s | 1m | 2m | 5m
    [Start Recording]
    Result: inline audio player with waveform

  🔒 LOCK DEVICE:
    [Lock Now] button (red, prominent)
    ConfirmationDialog before executing
    Schedule: time picker for automatic lock

  💬 SEND ALERT:
    TextField: "Type message to child..."
    Quick presets: "Come home" "Call me" "Stop using phone"
    [Send] button
    History: last 5 sent alerts

  📡 FORCE SYNC:
    [Sync Now] button
    Last sync: timestamp
    Status: "Syncing..." with spinner

  🔊 PLAY SOUND:
    [Find Device] button
    Help find lost phone

ALL COMMANDS use this pattern:
  1. Write to children/{childId}/commands collection
  2. Send FCM to child FCM token
  3. Open Firestore listener on that command document
  4. When status="done": show result
  5. Timeout after 30s: show error "Child device not responding"

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 17: WEEKLY/DAILY REPORTS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

REPORT PERIOD SELECTOR:
  Today | Yesterday | This Week | Last Week | This Month | Custom

WELLNESS SCORE (Canvas composable — animated gauge):
  Semicircle gauge, 0-100
  Score displayed large in center
  Color: red<40, amber 40-70, green>70
  Segments: Screen Time + Safety + Activity + Location

SUMMARY CARDS ROW:
  Screen Time | Messages | Alerts | Locations visited
  Each with vs-previous comparison and arrow

CHARTS SECTION:

  1. Daily Screen Time (MPAndroidChart BarChart):
     7 bars (Mon-Sun)
     Stacked by category (Social/Gaming/Entertainment/Education)
     Touch to see breakdown

  2. Top Apps (MPAndroidChart HorizontalBarChart):
     Top 10 by time, horizontal bars
     App icon + name + time

  3. Alert Frequency (MPAndroidChart LineChart):
     30-day line graph
     Critical/Warning/Info as separate lines

  4. Location Summary (PieChart):
     Time at Home/School/Elsewhere

AI SUMMARY TEXT:
  4-5 sentences summarizing the period
  Generated by Firebase Function (optional) or template-based
  Store in children/{childId}/reports/{date}/aiSummary

[Export PDF] button:
  Use Android's PDF generation (PdfDocument class)
  Save to Downloads folder
  Share via ShareCompat

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 18: DEVICE INFO
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

DEVICE CARD:
  Device name + model + Android version
  IMEI (masked ****1234 — tap to reveal)
  Phone number
  SafeNest agent version + last update

BATTERY HISTORY CHART:
  MPAndroidChart LineChart
  24-hour battery % line
  Charging periods shown as green background bands
  Current: X% | Charging: Yes/No | Health: Good

STORAGE:
  Horizontal stacked bar
  Apps | Photos | Videos | Other | Free
  Numbers below each segment

CONNECTIVITY LOG:
  WiFi networks: name + first connected + duration + data used
  SIM events: any SIM changes flagged in red
  VPN events: detected VPN usage flagged in amber

INSTALLED APPS:
  Full list from children/{childId}/installedApps
  Filter: All | User | System | Suspicious | Recently added
  Each: icon + name + version + installed date + permissions
  Tap: full permission list
  [Block App] [Approve] buttons

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 19: FAMILY CHAT + SOS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

SOS BANNER (shown at top of entire app when SOS active):
  Red banner, full width, pulsing
  "🚨 SOS — [Child Name] — [time]"
  [📞 Call Child] [📍 Open Map] [Resolve]
  Audio player: play SOS ambient recording
  Cannot be dismissed until parent resolves

FAMILY CHAT:
  Real-time chat from children/{childId}/chat
  Parent messages: right side, primary color bubble
  Child messages: left side, surface color bubble
  Quick replies: "Where are you?" "Call me" "Come home"
  Send location share: shows map thumbnail in bubble
  Read receipts: delivered/read

SOS HISTORY:
  List of all past SOS events
  Date + time + location + audio + resolved status
  Tap: see full details + map

CHECK-IN LOG:
  Automated check-ins from geofence events
  "✅ Arrived at School — 8:44 AM"
  Streak counter

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SCREEN 20: SETTINGS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

CHILD PROFILE CARD:
  Avatar (tap to change emoji)
  Name + age (editable)
  Device info
  [Edit] [Disconnect]

PARENT ACCOUNT:
  Email
  [Change Password]
  [Change PIN]
  Biometric: toggle

MONITORING SETTINGS:
  Each toggle: what to monitor
  Data retention: 7/30/90 days

NOTIFICATIONS:
  Critical alerts: always on
  Warning alerts: toggle
  Daily digest: toggle + time
  Quiet hours: time range

WEB FILTER RULES:
  SafeSearch: toggle
  YouTube Restricted: toggle
  Blocked categories: checkboxes

ACCOUNT DATA:
  [Export All Data]
  [Delete All Data] (red, confirmation required)

ABOUT:
  App version
  Agent version
  [Check for Agent Update]
  Childline India: 1098 (always visible link)

══════════════════════════════════════════════════════════════════
SECTION 4: COMPLETE PROJECT STRUCTURE
══════════════════════════════════════════════════════════════════

SafeNestParent/
├── app/src/main/java/com/safenest/parent/
│   ├── SafeNestApp.kt
│   ├── MainActivity.kt
│   ├── di/
│   │   ├── AppModule.kt
│   │   ├── FirebaseModule.kt
│   │   └── DatabaseModule.kt
│   ├── data/
│   │   ├── firebase/
│   │   │   ├── FirebaseManager.kt
│   │   │   ├── FirestoreRepository.kt
│   │   │   ├── RealtimeDbRepository.kt
│   │   │   ├── StorageRepository.kt
│   │   │   └── FcmRepository.kt
│   │   ├── local/
│   │   │   ├── ParentDatabase.kt
│   │   │   ├── dao/ (CachedAlertDao, CachedMessageDao)
│   │   │   └── entities/
│   │   ├── prefs/
│   │   │   └── ParentDataStore.kt
│   │   └── models/
│   │       └── (all data classes)
│   ├── domain/
│   │   ├── usecase/
│   │   └── mapper/
│   ├── presentation/
│   │   ├── navigation/
│   │   │   ├── SafeNestNavGraph.kt
│   │   │   └── SafeNestSidebar.kt
│   │   ├── dashboard/ (DashboardScreen + ViewModel)
│   │   ├── calls/ (CallsScreen + ViewModel)
│   │   ├── messages/ (MessagesScreen + ViewModel)
│   │   ├── social/ (WhatsAppScreen, InstagramScreen... x10)
│   │   ├── browser/ (BrowserHistoryScreen, SearchHistoryScreen)
│   │   ├── location/ (LocationScreen, HistoryScreen, GeofenceScreen)
│   │   ├── activity/ (AppUsageScreen, AppDetailScreen)
│   │   ├── rules/ (AppLimitsScreen, SchedulesScreen)
│   │   ├── alerts/ (AlertsScreen, AlertDetailScreen, KeywordScreen)
│   │   ├── controls/ (RemoteControlsScreen)
│   │   ├── media/ (MediaVaultScreen, PhotoViewer, VideoPlayer)
│   │   ├── reports/ (ReportsScreen, DailyReportScreen)
│   │   ├── device/ (DeviceInfoScreen)
│   │   ├── chat/ (FamilyChatScreen, SosCenterScreen)
│   │   ├── settings/ (SettingsScreen)
│   │   └── auth/ (LoginScreen, SignupScreen)
│   ├── ui/
│   │   ├── theme/
│   │   │   ├── Color.kt
│   │   │   ├── Typography.kt
│   │   │   ├── Theme.kt
│   │   │   └── Shape.kt
│   │   └── components/
│   │       ├── SafeNestSidebar.kt
│   │       ├── StatusCard.kt
│   │       ├── StatCard.kt
│   │       ├── AlertCard.kt
│   │       ├── TimelineItem.kt
│   │       ├── MessageBubble.kt
│   │       ├── ControlCard.kt
│   │       ├── OsmMapComposable.kt
│   │       ├── WellnessGauge.kt
│   │       ├── UsageHeatmap.kt
│   │       ├── WordCloud.kt
│   │       ├── LoadingSkeleton.kt
│   │       ├── EmptyState.kt
│   │       ├── ConfirmDialog.kt
│   │       └── CommandStatusBanner.kt
│   ├── services/
│   │   └── ParentFCMService.kt
│   ├── workers/
│   │   └── BackgroundSyncWorker.kt
│   └── utils/
│       ├── DateUtils.kt
│       ├── FormatUtils.kt
│       ├── ExportUtils.kt
│       └── PdfGenerator.kt
├── app/src/main/res/
│   ├── xml/network_security_config.xml
│   └── values/strings.xml
└── app/build.gradle.kts

══════════════════════════════════════════════════════════════════
SECTION 5: COMPLETE CODE — EVERY KEY FILE
══════════════════════════════════════════════════════════════════

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: ui/theme/Color.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
val Background = Color(0xFF0D1117)
val Surface = Color(0xFF161B22)
val Surface2 = Color(0xFF21262D)
val Surface3 = Color(0xFF30363D)
val BorderColor = Color(0xFF30363D)
val Primary = Color(0xFF238636)
val PrimaryVariant = Color(0xFF2EA043)
val AccentBlue = Color(0xFF1F6FEB)
val AccentTeal = Color(0xFF00B4AC)
val SuccessGreen = Color(0xFF3FB950)
val WarningAmber = Color(0xFFD29922)
val DangerRed = Color(0xFFF85149)
val CriticalRed = Color(0xFFFF7B72)
val PurpleAI = Color(0xFFBC8CFF)
val TextPrimary = Color(0xFFE6EDF3)
val TextSecondary = Color(0xFF8B949E)
val TextMuted = Color(0xFF484F58)
val SidebarBg = Color(0xFF010409)
val SidebarActive = Color(0xFF161B22)
val SidebarText = Color(0xFFCDD9E5)
val OnlineGreen = Color(0xFF3FB950)
val OfflineGrey = Color(0xFF484F58)

val DarkColorScheme = darkColorScheme(
  primary = Primary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFF1A3A24),
  background = Background,
  onBackground = TextPrimary,
  surface = Surface,
  onSurface = TextPrimary,
  surfaceVariant = Surface2,
  onSurfaceVariant = TextSecondary,
  error = DangerRed,
  secondary = AccentTeal,
  tertiary = PurpleAI,
  outline = BorderColor
)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/navigation/SafeNestSidebar.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun SafeNestSidebar(
  currentRoute: String,
  onNavigate: (String) -> Unit,
  childName: String,
  isOnline: Boolean,
  unreadAlerts: Int,
  onClose: () -> Unit
) {
  ModalDrawerSheet(
    drawerContainerColor = SidebarBg,
    modifier = Modifier.width(280.dp)
  ) {
    // Child status header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Avatar circle
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(Primary),
        contentAlignment = Alignment.Center
      ) {
        Text("👦", fontSize = 20.sp)
      }
      Spacer(Modifier.width(12.dp))
      Column {
        Text(childName, color = SidebarText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (isOnline) OnlineGreen else OfflineGrey)
          )
          Spacer(Modifier.width(4.dp))
          Text(
            if (isOnline) "Online" else "Offline",
            color = if (isOnline) OnlineGreen else OfflineGrey,
            fontSize = 12.sp
          )
        }
      }
    }

    HorizontalDivider(color = BorderColor)

    LazyColumn(modifier = Modifier.fillMaxHeight()) {
      // OVERVIEW section
      item { SidebarSectionHeader("OVERVIEW") }
      item { SidebarItem("Dashboard", Icons.Default.Dashboard, Screen.Dashboard.route, currentRoute, onNavigate) }
      item { SidebarItem("Phone Activities", Icons.Default.PhoneAndroid, Screen.Activities.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("BASIC INFO") }
      item { SidebarItem("Calls", Icons.Default.Phone, Screen.Calls.route, currentRoute, onNavigate) }
      item { SidebarItem("SMS Messages", Icons.Default.Sms, Screen.Sms.route, currentRoute, onNavigate) }
      item { SidebarItem("Contacts", Icons.Default.Contacts, Screen.Contacts.route, currentRoute, onNavigate) }
      item { SidebarItem("Photos & Videos", Icons.Default.PhotoLibrary, Screen.Media.route, currentRoute, onNavigate) }
      item { SidebarItem("Installed Apps", Icons.Default.Apps, Screen.InstalledApps.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("SOCIAL APPS") }
      item { SidebarItem("WhatsApp", Icons.Default.Message, Screen.WhatsApp.route, currentRoute, onNavigate) }
      item { SidebarItem("Instagram", Icons.Default.CameraAlt, Screen.Instagram.route, currentRoute, onNavigate) }
      item { SidebarItem("Telegram", Icons.Default.Send, Screen.Telegram.route, currentRoute, onNavigate) }
      item { SidebarItem("Snapchat", Icons.Default.PhotoCamera, Screen.Snapchat.route, currentRoute, onNavigate) }
      item { SidebarItem("TikTok", Icons.Default.MusicNote, Screen.TikTok.route, currentRoute, onNavigate) }
      item { SidebarItem("Discord", Icons.Default.Forum, Screen.Discord.route, currentRoute, onNavigate) }
      item { SidebarItem("More Apps", Icons.Default.MoreHoriz, Screen.MoreApps.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("BROWSER") }
      item { SidebarItem("Browser History", Icons.Default.History, Screen.BrowserHistory.route, currentRoute, onNavigate) }
      item { SidebarItem("Search History", Icons.Default.Search, Screen.SearchHistory.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("LOCATION") }
      item { SidebarItem("Real-time Location", Icons.Default.LocationOn, Screen.Location.route, currentRoute, onNavigate) }
      item { SidebarItem("Location History", Icons.Default.Timeline, Screen.LocationHistory.route, currentRoute, onNavigate) }
      item { SidebarItem("Geofences", Icons.Default.Map, Screen.Geofences.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("SCREEN TIME") }
      item { SidebarItem("App Usage", Icons.Default.BarChart, Screen.AppUsage.route, currentRoute, onNavigate) }
      item { SidebarItem("App Limits", Icons.Default.Timer, Screen.AppLimits.route, currentRoute, onNavigate) }
      item { SidebarItem("Schedules", Icons.Default.Schedule, Screen.Schedules.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("REMOTE CONTROL") }
      item { SidebarItem("Controls", Icons.Default.SettingsRemote, Screen.Controls.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("ALERTS") }
      item {
        SidebarItemBadged(
          "Alerts", Icons.Default.Notifications,
          Screen.Alerts.route, currentRoute, onNavigate,
          badge = unreadAlerts
        )
      }
      item { SidebarItem("Keywords", Icons.Default.Key, Screen.Keywords.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("REPORTS") }
      item { SidebarItem("Reports", Icons.Default.Assessment, Screen.Reports.route, currentRoute, onNavigate) }
      item { SidebarItem("Activity Log", Icons.Default.List, Screen.ActivityLog.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("DEVICE") }
      item { SidebarItem("Device Info", Icons.Default.PhoneAndroid, Screen.DeviceInfo.route, currentRoute, onNavigate) }

      item { HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp)) }
      item { SidebarSectionHeader("FAMILY") }
      item { SidebarItem("Family Chat", Icons.Default.Chat, Screen.Chat.route, currentRoute, onNavigate) }
      item { SidebarItem("SOS Center", Icons.Default.Warning, Screen.SOS.route, currentRoute, onNavigate) }
      item { SidebarItem("Settings", Icons.Default.Settings, Screen.Settings.route, currentRoute, onNavigate) }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
fun SidebarItem(
  label: String,
  icon: ImageVector,
  route: String,
  currentRoute: String,
  onNavigate: (String) -> Unit
) {
  val isSelected = currentRoute == route
  NavigationDrawerItem(
    icon = { Icon(icon, null, tint = if (isSelected) Primary else TextSecondary, modifier = Modifier.size(18.dp)) },
    label = { Text(label, color = if (isSelected) TextPrimary else SidebarText, fontSize = 14.sp) },
    selected = isSelected,
    onClick = { onNavigate(route) },
    colors = NavigationDrawerItemDefaults.colors(
      selectedContainerColor = Surface,
      unselectedContainerColor = Color.Transparent,
      selectedTextColor = TextPrimary,
      unselectedTextColor = SidebarText
    ),
    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
  )
}

@Composable
fun SidebarSectionHeader(title: String) {
  Text(
    title,
    color = TextMuted,
    fontSize = 11.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = 1.sp,
    modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
  )
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: MainActivity.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SafeNestTheme {
        SafeNestApp()
      }
    }
  }
}

@Composable
fun SafeNestApp() {
  val navController = rememberNavController()
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val authViewModel: AuthViewModel = hiltViewModel()
  val authState by authViewModel.authState.collectAsState()
  val appViewModel: AppViewModel = hiltViewModel()
  val childProfile by appViewModel.childProfile.collectAsState()
  val liveStatus by appViewModel.liveStatus.collectAsState()
  val unreadAlerts by appViewModel.unreadAlerts.collectAsState()

  // SOS detection — show full screen alert
  val sosEvents by appViewModel.activeSosEvents.collectAsState()
  if (sosEvents.isNotEmpty()) {
    SosAlertOverlay(
      sosEvent = sosEvents.first(),
      onResolve = { appViewModel.resolveSos(it) }
    )
  }

  when (authState) {
    is AuthState.Loading -> SplashScreen()
    is AuthState.Unauthenticated -> {
      NavHost(navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignupScreen(navController) }
        composable("setup") { SetupScreen(navController) }
        composable("pairing") { PairingScreen(navController) }
      }
    }
    is AuthState.Authenticated -> {
      val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""

      ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
          SafeNestSidebar(
            currentRoute = currentRoute,
            onNavigate = { route ->
              scope.launch { drawerState.close() }
              navController.navigate(route) {
                popUpTo(Screen.Dashboard.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
              }
            },
            childName = childProfile.name,
            isOnline = liveStatus.online,
            unreadAlerts = unreadAlerts,
            onClose = { scope.launch { drawerState.close() } }
          )
        }
      ) {
        Scaffold(
          topBar = {
            SafeNestTopBar(
              currentRoute = currentRoute,
              childName = childProfile.name,
              isOnline = liveStatus.online,
              unreadAlerts = unreadAlerts,
              onMenuClick = { scope.launch { drawerState.open() } },
              onAlertsClick = { navController.navigate(Screen.Alerts.route) }
            )
          }
        ) { padding ->
          SafeNestNavGraph(
            navController = navController,
            modifier = Modifier.padding(padding)
          )
        }
      }
    }
  }
}

@Composable
fun SafeNestTopBar(
  currentRoute: String,
  childName: String,
  isOnline: Boolean,
  unreadAlerts: Int,
  onMenuClick: () -> Unit,
  onAlertsClick: () -> Unit
) {
  TopAppBar(
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          getScreenTitle(currentRoute),
          color = TextPrimary,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp
        )
      }
    },
    navigationIcon = {
      IconButton(onClick = onMenuClick) {
        Icon(Icons.Default.Menu, "Menu", tint = TextSecondary)
      }
    },
    actions = {
      // Online status pill
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(100.dp))
          .background(if (isOnline) Color(0xFF1A3A24) else Surface2)
          .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(if (isOnline) OnlineGreen else OfflineGrey)
        )
        Spacer(Modifier.width(6.dp))
        Text(
          if (isOnline) "Online" else "Offline",
          color = if (isOnline) OnlineGreen else OfflineGrey,
          fontSize = 12.sp
        )
      }

      Spacer(Modifier.width(8.dp))

      // Alerts bell with badge
      BadgedBox(
        badge = {
          if (unreadAlerts > 0) {
            Badge(containerColor = DangerRed) {
              Text(if (unreadAlerts > 99) "99+" else unreadAlerts.toString(), fontSize = 9.sp)
            }
          }
        }
      ) {
        IconButton(onClick = onAlertsClick) {
          Icon(Icons.Default.Notifications, "Alerts", tint = TextSecondary)
        }
      }
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = Surface,
      titleContentColor = TextPrimary
    )
  )
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: data/firebase/FirestoreRepository.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Complete Firebase reads — every function:

// Extension: convert Firebase DocumentSnapshot to Flow
fun Query.asFlow(): Flow<QuerySnapshot> = callbackFlow {
  val listener = addSnapshotListener { snapshot, error ->
    if (error != null) { close(error); return@addSnapshotListener }
    snapshot?.let { trySend(it) }
  }
  awaitClose { listener.remove() }
}

fun DocumentReference.asFlow(): Flow<DocumentSnapshot> = callbackFlow {
  val listener = addSnapshotListener { snapshot, error ->
    if (error != null) { close(error); return@addSnapshotListener }
    snapshot?.let { trySend(it) }
  }
  awaitClose { listener.remove() }
}

// Realtime DB extension
fun DatabaseReference.asFlow(): Flow<DataSnapshot> = callbackFlow {
  val listener = object : ValueEventListener {
    override fun onDataChange(snapshot: DataSnapshot) { trySend(snapshot) }
    override fun onCancelled(error: DatabaseError) { close(error.toException()) }
  }
  addValueEventListener(listener)
  awaitClose { removeEventListener(listener) }
}

@Singleton
class FirestoreRepository @Inject constructor(
  private val firebase: FirebaseManager
) {
  private val childId get() = firebase.auth.currentUser?.uid
    ?.let { /* get from DataStore */ } ?: ""

  fun childCollection(name: String) =
    firebase.firestore.collection("children").document(childId).collection(name)

  // ── LIVE STATUS ──
  fun observeStatus(): Flow<ChildStatus> =
    firebase.realtimeDb.getReference("status/$childId").asFlow().map { snap ->
      ChildStatus(
        online = snap.child("online").getValue(Boolean::class.java) ?: false,
        lastSeen = snap.child("lastSeen").getValue(Long::class.java) ?: 0L,
        batteryLevel = snap.child("batteryLevel").getValue(Int::class.java) ?: 0,
        batteryCharging = snap.child("batteryCharging").getValue(Boolean::class.java) ?: false,
        networkType = snap.child("networkType").getValue(String::class.java) ?: "",
        wifiName = snap.child("wifiName").getValue(String::class.java) ?: "",
        latitude = snap.child("latitude").getValue(Double::class.java) ?: 0.0,
        longitude = snap.child("longitude").getValue(Double::class.java) ?: 0.0,
        accuracy = snap.child("accuracy").getValue(Double::class.java) ?: 0.0,
        speed = snap.child("speed").getValue(Double::class.java) ?: 0.0,
        locationUpdatedAt = snap.child("locationUpdatedAt").getValue(Long::class.java) ?: 0L,
        currentApp = snap.child("currentApp").getValue(String::class.java) ?: "",
        screenOn = snap.child("screenOn").getValue(Boolean::class.java) ?: false
      )
    }

  // ── ALERTS ──
  fun observeAlerts(): Flow<List<Alert>> =
    childCollection("alerts")
      .whereEqualTo("isDismissed", false)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(100)
      .asFlow()
      .map { snap -> snap.documents.mapNotNull { it.toAlert() } }

  suspend fun dismissAlert(alertId: String) {
    childCollection("alerts").document(alertId).update(
      mapOf("isDismissed" to true, "dismissedAt" to FieldValue.serverTimestamp())
    ).await()
  }

  suspend fun markAlertRead(alertId: String) {
    childCollection("alerts").document(alertId).update("isRead", true).await()
  }

  // ── MESSAGES (paginated) ──
  suspend fun getMessages(
    platform: String? = null,
    contactId: String? = null,
    startDate: Long? = null,
    startAfter: DocumentSnapshot? = null,
    limit: Int = 50
  ): Pair<List<Message>, DocumentSnapshot?> {
    var query = childCollection("messages")
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())

    platform?.let { query = query.whereEqualTo("platform", it) }
    contactId?.let { query = query.whereEqualTo("contactId", it) }
    startDate?.let { query = query.whereGreaterThanOrEqualTo("timestamp",
      Timestamp(it/1000, 0)) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    return Pair(
      result.documents.mapNotNull { it.toMessage() },
      result.documents.lastOrNull()
    )
  }

  // ── CALLS (paginated) ──
  suspend fun getCalls(
    direction: String? = null,
    startAfter: DocumentSnapshot? = null,
    limit: Int = 50
  ): Pair<List<Call>, DocumentSnapshot?> {
    var query = childCollection("calls")
      .orderBy("startTime", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    direction?.let { query = query.whereEqualTo("direction", it) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    return Pair(result.documents.mapNotNull { it.toCall() }, result.documents.lastOrNull())
  }

  // ── LOCATION ──
  suspend fun getLocationHistory(startDate: Long, endDate: Long): List<LocationPoint> =
    childCollection("locations")
      .whereGreaterThanOrEqualTo("timestamp", Timestamp(startDate/1000, 0))
      .whereLessThanOrEqualTo("timestamp", Timestamp(endDate/1000, 0))
      .orderBy("timestamp", Query.Direction.ASCENDING)
      .get().await()
      .documents.mapNotNull { it.toLocationPoint() }

  // ── APP USAGE ──
  suspend fun getDailyUsage(date: String): List<UsageDaily> {
    val snapshot = firebase.firestore
      .collection("children").document(childId)
      .collection("usageDaily").document(date)
      .collection("stats").get().await()
    return snapshot.documents.mapNotNull { it.toUsageDaily() }
      .sortedByDescending { it.totalSeconds }
  }

  suspend fun getAppSessions(
    packageName: String? = null,
    startDate: Long,
    endDate: Long,
    limit: Int = 100
  ): List<AppSession> {
    var query = childCollection("appSessions")
      .whereGreaterThanOrEqualTo("startTime", Timestamp(startDate/1000, 0))
      .whereLessThanOrEqualTo("startTime", Timestamp(endDate/1000, 0))
      .orderBy("startTime", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    packageName?.let { query = query.whereEqualTo("packageName", it) }
    return query.get().await().documents.mapNotNull { it.toAppSession() }
  }

  // ── WEB HISTORY ──
  suspend fun getWebHistory(
    isBlocked: Boolean? = null,
    startAfter: DocumentSnapshot? = null,
    limit: Int = 50
  ): Pair<List<WebHistory>, DocumentSnapshot?> {
    var query = childCollection("webHistory")
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    isBlocked?.let { query = query.whereEqualTo("isBlocked", it) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    return Pair(result.documents.mapNotNull { it.toWebHistory() }, result.documents.lastOrNull())
  }

  // ── SEARCHES ──
  suspend fun getSearchHistory(platform: String? = null): List<SearchEntry> {
    var query = childCollection("searches")
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(200)
    platform?.let { query = query.whereEqualTo("platform", it) }
    return query.get().await().documents.mapNotNull { it.toSearchEntry() }
  }

  // ── GEOFENCES ──
  fun observeGeofences(): Flow<List<GeofenceData>> =
    childCollection("geofences").asFlow()
      .map { snap -> snap.documents.mapNotNull { it.toGeofence() } }

  suspend fun addGeofence(zone: GeofenceData) {
    childCollection("geofences").add(zone.toMap()).await()
  }

  suspend fun updateGeofence(zoneId: String, updates: Map<String, Any>) {
    childCollection("geofences").document(zoneId).update(updates).await()
  }

  suspend fun deleteGeofence(zoneId: String) {
    childCollection("geofences").document(zoneId).delete().await()
  }

  // ── MEDIA ──
  suspend fun getMedia(type: String? = null, limit: Int = 50,
    startAfter: DocumentSnapshot? = null): Pair<List<MediaCapture>, DocumentSnapshot?> {
    var query = childCollection("media")
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .limit(limit.toLong())
    type?.let { query = query.whereEqualTo("type", it) }
    startAfter?.let { query = query.startAfter(it) }

    val result = query.get().await()
    return Pair(result.documents.mapNotNull { it.toMediaCapture() }, result.documents.lastOrNull())
  }

  // ── COMMANDS ──
  suspend fun sendCommand(type: String, params: Map<String, Any> = emptyMap()): String {
    val ref = childCollection("commands").add(mapOf(
      "type" to type,
      "params" to params,
      "status" to "pending",
      "createdAt" to FieldValue.serverTimestamp()
    )).await()
    return ref.id
  }

  fun observeCommand(commandId: String): Flow<Command> =
    childCollection("commands").document(commandId).asFlow()
      .map { snap ->
        Command(
          id = snap.id,
          type = snap.getString("type") ?: "",
          status = snap.getString("status") ?: "pending",
          result = snap.get("result") as? Map<String, Any> ?: emptyMap()
        )
      }

  // ── CHAT ──
  fun observeChat(): Flow<List<ChatMessage>> =
    childCollection("chat")
      .orderBy("timestamp", Query.Direction.ASCENDING)
      .limitToLast(100)
      .asFlow()
      .map { snap -> snap.documents.mapNotNull { it.toChatMessage() } }

  suspend fun sendChatMessage(text: String) {
    val parentId = firebase.auth.currentUser?.uid ?: return
    childCollection("chat").add(mapOf(
      "senderId" to parentId,
      "senderRole" to "parent",
      "text" to text,
      "type" to "text",
      "timestamp" to FieldValue.serverTimestamp()
    )).await()
  }

  // ── SOS ──
  fun observeSosEvents(): Flow<List<SosEvent>> =
    childCollection("sos")
      .whereEqualTo("resolvedAt", null)
      .orderBy("timestamp", Query.Direction.DESCENDING)
      .asFlow()
      .map { snap -> snap.documents.mapNotNull { it.toSosEvent() } }

  suspend fun resolveSos(sosId: String) {
    childCollection("sos").document(sosId).update(mapOf(
      "resolvedAt" to FieldValue.serverTimestamp(),
      "resolvedBy" to firebase.auth.currentUser?.uid
    )).await()
  }

  // ── RULES ──
  fun observeScreenTimeRules(): Flow<ScreenTimeRules?> =
    firebase.firestore.collection("children").document(childId)
      .collection("rules").document("screenTime").asFlow()
      .map { snap -> if (snap.exists()) snap.toScreenTimeRules() else null }

  suspend fun updateScreenTimeRules(rules: ScreenTimeRules) {
    firebase.firestore.collection("children").document(childId)
      .collection("rules").document("screenTime")
      .set(rules.toMap(), SetOptions.merge()).await()
  }

  suspend fun updateWebFilterRules(rules: WebFilterRules) {
    firebase.firestore.collection("children").document(childId)
      .collection("rules").document("webFilter")
      .set(rules.toMap(), SetOptions.merge()).await()
  }

  // ── KEYWORDS ──
  suspend fun getKeywordsConfig(): KeywordsConfig {
    val doc = firebase.firestore.collection("children").document(childId)
      .collection("rules").document("keywords").get().await()
    return doc.toKeywordsConfig()
  }

  suspend fun updateKeywords(config: KeywordsConfig) {
    firebase.firestore.collection("children").document(childId)
      .collection("rules").document("keywords")
      .set(config.toMap(), SetOptions.merge()).await()
  }

  // ── INSTALLED APPS ──
  suspend fun getInstalledApps(): List<InstalledApp> =
    childCollection("installedApps")
      .orderBy("installedAt", Query.Direction.DESCENDING)
      .get().await()
      .documents.mapNotNull { it.toInstalledApp() }

  suspend fun approveApp(packageName: String) {
    childCollection("installedApps").document(packageName)
      .update("isApproved", true).await()
  }

  suspend fun blockApp(packageName: String) {
    childCollection("installedApps").document(packageName)
      .update("isBlocked", true).await()
  }

  // ── CONTACTS ──
  suspend fun getContacts(): List<Contact> =
    childCollection("contacts")
      .orderBy("totalMessagesSent", Query.Direction.DESCENDING)
      .get().await()
      .documents.mapNotNull { it.toContact() }

  suspend fun blockContact(contactId: String) {
    childCollection("contacts").document(contactId)
      .update(mapOf("isBlocked" to true, "riskLevel" to "blocked")).await()
  }

  // ── REPORTS ──
  suspend fun getDailyReport(date: String): DailyReport? {
    val doc = firebase.firestore.collection("children").document(childId)
      .collection("reports").document(date).get().await()
    return if (doc.exists()) doc.toDailyReport() else null
  }

  // ── CHILD PROFILE ──
  fun observeChildProfile(): Flow<Child> =
    firebase.firestore.collection("children").document(childId).asFlow()
      .map { snap -> snap.toChild() }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: data/firebase/FcmRepository.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Send FCM commands to child device using HTTP v1 API:

@Singleton
class FcmRepository @Inject constructor(
  private val okHttpClient: OkHttpClient,
  private val firebase: FirebaseManager
) {
  suspend fun sendCommandToChild(
    childFcmToken: String,
    commandId: String,
    commandType: String,
    params: Map<String, Any> = emptyMap()
  ) = withContext(Dispatchers.IO) {
    // Use Legacy HTTP API (simpler, works with server key)
    val serverKey = BuildConfig.FCM_SERVER_KEY
    val body = JSONObject().apply {
      put("to", childFcmToken)
      put("priority", "high")
      put("data", JSONObject().apply {
        put("commandType", commandType)
        put("commandId", commandId)
        put("params", Gson().toJson(params))
      })
    }

    val request = Request.Builder()
      .url("https://fcm.googleapis.com/fcm/send")
      .header("Authorization", "key=$serverKey")
      .header("Content-Type", "application/json")
      .post(body.toString().toRequestBody("application/json".toMediaType()))
      .build()

    val response = okHttpClient.newCall(request).execute()
    if (!response.isSuccessful) {
      throw Exception("FCM failed: ${response.code} - ${response.body?.string()}")
    }
  }

  suspend fun getChildFcmToken(childId: String): String {
    val doc = firebase.firestore.collection("children").document(childId).get().await()
    return doc.getString("fcmToken") ?: throw Exception("Child FCM token not found. Child may be offline.")
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/controls/ControlsViewModel.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@HiltViewModel
class ControlsViewModel @Inject constructor(
  private val firestoreRepo: FirestoreRepository,
  private val fcmRepo: FcmRepository,
  private val dataStore: ParentDataStore
) : ViewModel() {

  private val childId = dataStore.getActiveChildId()

  private val _commandState = MutableStateFlow<CommandState>(CommandState.Idle)
  val commandState = _commandState.asStateFlow()

  private val _lastMediaUrl = MutableStateFlow<String?>(null)
  val lastMediaUrl = _lastMediaUrl.asStateFlow()

  fun sendCommand(type: String, params: Map<String, Any> = emptyMap()) {
    viewModelScope.launch {
      _commandState.value = CommandState.Sending
      try {
        // 1. Write command to Firestore
        val commandId = firestoreRepo.sendCommand(type, params)

        // 2. Send FCM to wake child device
        val token = fcmRepo.getChildFcmToken(childId)
        fcmRepo.sendCommandToChild(token, commandId, type, params)

        _commandState.value = CommandState.Waiting(commandId)

        // 3. Listen for result with 30s timeout
        withTimeoutOrNull(30_000L) {
          firestoreRepo.observeCommand(commandId).collect { cmd ->
            when (cmd.status) {
              "done" -> {
                val mediaUrl = cmd.result["storageUrl"] as? String
                  ?: cmd.result["downloadUrl"] as? String
                mediaUrl?.let { _lastMediaUrl.value = it }
                _commandState.value = CommandState.Done(cmd.result)
                return@collect
              }
              "failed" -> {
                _commandState.value = CommandState.Failed(
                  cmd.result["error"] as? String ?: "Command failed on device"
                )
                return@collect
              }
            }
          }
        } ?: run {
          _commandState.value = CommandState.Failed("No response from device after 30 seconds")
        }

      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        _commandState.value = CommandState.Failed(e.message ?: "Failed to send command")
      }
    }
  }

  fun takeScreenshot() = sendCommand("screenshot")
  fun captureCamera(front: Boolean) = sendCommand("cameraSnapshot", mapOf("camera" to if(front) "front" else "back"))
  fun recordAmbient(seconds: Int) = sendCommand("ambientRecord", mapOf("durationSeconds" to seconds))
  fun lockDevice() = sendCommand("lockDevice")
  fun blockApps(block: Boolean) = sendCommand("setAppBlock", mapOf("blocked" to block))
  fun blockInternet(block: Boolean) = sendCommand("blockInternet", mapOf("block" to block))
  fun sendAlert(message: String) = sendCommand("sendAlert", mapOf("message" to message))
  fun forceSync() = sendCommand("forceSync")
  fun playSound() = sendCommand("playSound")
  fun reset() { _commandState.value = CommandState.Idle }
}

sealed class CommandState {
  object Idle : CommandState()
  object Sending : CommandState()
  data class Waiting(val commandId: String) : CommandState()
  data class Done(val result: Map<String, Any>) : CommandState()
  data class Failed(val error: String) : CommandState()
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: ui/components/OsmMapComposable.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun SafeNestMap(
  modifier: Modifier = Modifier,
  childLat: Double,
  childLng: Double,
  locationHistory: List<LocationPoint> = emptyList(),
  geofences: List<GeofenceData> = emptyList(),
  onMapReady: (MapView) -> Unit = {}
) {
  val context = LocalContext.current

  val mapView = remember {
    MapView(context).apply {
      setTileSource(TileSourceFactory.MAPNIK)
      setMultiTouchControls(true)
      isTilesScaledToDpi = true
    }
  }

  LaunchedEffect(Unit) {
    Configuration.getInstance().apply {
      userAgentValue = context.packageName
      osmdroidBasePath = context.filesDir
      osmdroidTileCache = File(context.cacheDir, "osmdroid")
    }
  }

  AndroidView(
    factory = { mapView },
    modifier = modifier,
    update = { map ->
      map.overlays.clear()

      // Child location marker with pulsing effect
      if (childLat != 0.0 && childLng != 0.0) {
        val marker = Marker(map).apply {
          position = GeoPoint(childLat, childLng)
          setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
          title = "Child Location"
          // Custom green circular marker
          icon = createChildMarkerDrawable(context)
        }
        map.overlays.add(marker)
        map.controller.animateTo(GeoPoint(childLat, childLng), 15.0, 800L)
      }

      // Location history trail
      if (locationHistory.size > 1) {
        val polyline = Polyline(map).apply {
          setPoints(locationHistory.map { GeoPoint(it.latitude, it.longitude) })
          outlinePaint.color = 0xFF1F6FEB.toInt()
          outlinePaint.strokeWidth = 5f
          outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
        }
        map.overlays.add(polyline)
      }

      // Geofence circles
      geofences.forEach { zone ->
        val fillColor = when (zone.type) {
          "home" -> 0x253FB950.toInt()
          "school" -> 0x251F6FEB.toInt()
          "danger" -> 0x25F85149.toInt()
          else -> 0x25BC8CFF.toInt()
        }
        val strokeColor = when (zone.type) {
          "home" -> 0xFF3FB950.toInt()
          "school" -> 0xFF1F6FEB.toInt()
          "danger" -> 0xFFF85149.toInt()
          else -> 0xFFBC8CFF.toInt()
        }
        val circle = Polygon(map).apply {
          points = Polygon.pointsAsCircle(GeoPoint(zone.latitude, zone.longitude), zone.radiusMeters)
          fillPaint.color = fillColor
          outlinePaint.color = strokeColor
          outlinePaint.strokeWidth = 2f
          title = zone.name
        }
        map.overlays.add(circle)
      }

      map.invalidate()
    }
  )

  DisposableEffect(Unit) {
    onDispose { mapView.onDetach() }
  }
}

// Reverse geocoding using Nominatim (free)
suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): String {
  return withContext(Dispatchers.IO) {
    try {
      // Try Android Geocoder first
      val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
      geocoder.getFromLocation(lat, lng, 1)
        ?.firstOrNull()?.getAddressLine(0) ?: ""
    } catch (e: Exception) {
      try {
        // Fallback to Nominatim
        val url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lng"
        val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        conn.setRequestProperty("User-Agent", "SafeNest/1.0")
        val json = conn.inputStream.bufferedReader().readText()
        val obj = org.json.JSONObject(json)
        obj.optString("display_name", "")
      } catch (e2: Exception) { "" }
    }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: ui/components/WellnessGauge.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun WellnessGauge(
  score: Int,
  modifier: Modifier = Modifier
) {
  val animatedScore by animateIntAsState(targetValue = score, animationSpec = tween(1000))
  val color = when {
    score >= 80 -> SuccessGreen
    score >= 60 -> WarningAmber
    else -> DangerRed
  }
  val label = when {
    score >= 80 -> "Excellent"
    score >= 70 -> "Good"
    score >= 50 -> "Fair"
    else -> "Needs Attention"
  }

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(200.dp)) {
      val sweepAngle = (animatedScore / 100f) * 180f
      // Background arc
      drawArc(
        color = Surface2,
        startAngle = 180f, sweepAngle = 180f,
        useCenter = false,
        style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
      )
      // Score arc
      drawArc(
        color = color,
        startAngle = 180f, sweepAngle = sweepAngle,
        useCenter = false,
        style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.offset(y = 20.dp)) {
      Text("$animatedScore", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = color)
      Text(label, fontSize = 14.sp, color = TextSecondary)
      Text("/ 100", fontSize = 12.sp, color = TextMuted)
    }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: ui/components/UsageHeatmap.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun UsageHeatmap(
  data: Array<IntArray>,  // [7 days][24 hours] in seconds
  modifier: Modifier = Modifier
) {
  val maxValue = data.flatMap { it.toList() }.maxOrNull()?.toFloat() ?: 1f
  val days = listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat")
  val hours = (0..23).map { if (it % 6 == 0) "${it}h" else "" }

  Column(modifier = modifier) {
    // Hours header
    Row(modifier = Modifier.fillMaxWidth()) {
      Spacer(Modifier.width(32.dp))
      hours.forEach { label ->
        Text(label, modifier = Modifier.weight(1f), fontSize = 9.sp,
          color = TextMuted, textAlign = TextAlign.Center)
      }
    }
    data.forEachIndexed { dayIndex, hourData ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(days[dayIndex], modifier = Modifier.width(32.dp),
          fontSize = 10.sp, color = TextSecondary)
        hourData.forEachIndexed { hourIndex, value ->
          val intensity = if (maxValue > 0) value / maxValue else 0f
          val cellColor = Primary.copy(alpha = intensity.coerceIn(0f, 1f).let {
            if (it < 0.05f && value == 0) 0f else it.coerceAtLeast(0.1f)
          })
          Box(
            modifier = Modifier
              .weight(1f)
              .aspectRatio(1f)
              .padding(1.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(if (value == 0) Surface2 else cellColor)
          )
        }
      }
    }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: services/ParentFCMService.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Receive alerts FROM child app:

@AndroidEntryPoint
class ParentFCMService : FirebaseMessagingService() {

  override fun onMessageReceived(message: RemoteMessage) {
    val alertType = message.data["alertType"] ?: message.notification?.title ?: return
    val severity = message.data["severity"] ?: "info"
    val title = message.data["title"] ?: message.notification?.title ?: "SafeNest Alert"
    val body = message.data["body"] ?: message.notification?.body ?: ""

    val notifManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    createChannels(notifManager)

    val channelId = when (severity) {
      "critical" -> CRITICAL_CHANNEL
      "warning" -> WARNING_CHANNEL
      else -> INFO_CHANNEL
    }

    // SOS: full-screen intent
    if (alertType == "sos_activated") {
      val fullScreenIntent = PendingIntent.getActivity(
        this, 0,
        Intent(this, MainActivity::class.java).apply {
          putExtra("navigate_to", "sos")
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val notif = NotificationCompat.Builder(this, CRITICAL_CHANNEL)
        .setContentTitle("🚨 SOS — $title")
        .setContentText(body)
        .setSmallIcon(R.drawable.ic_shield)
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setFullScreenIntent(fullScreenIntent, true)
        .setOngoing(true)
        .setAutoCancel(false)
        .build()

      notifManager.notify(SOS_NOTIF_ID, notif)
      return
    }

    val notif = NotificationCompat.Builder(this, channelId)
      .setContentTitle(title)
      .setContentText(body)
      .setSmallIcon(R.drawable.ic_shield)
      .setPriority(when(severity) {
        "critical" -> NotificationCompat.PRIORITY_MAX
        "warning" -> NotificationCompat.PRIORITY_HIGH
        else -> NotificationCompat.PRIORITY_DEFAULT
      })
      .setAutoCancel(true)
      .build()

    notifManager.notify(System.currentTimeMillis().toInt(), notif)
  }

  private fun createChannels(manager: NotificationManager) {
    listOf(
      NotificationChannel(CRITICAL_CHANNEL, "Critical Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
        enableLights(true); lightColor = android.graphics.Color.RED; enableVibration(true)
      },
      NotificationChannel(WARNING_CHANNEL, "Warnings", NotificationManager.IMPORTANCE_HIGH),
      NotificationChannel(INFO_CHANNEL, "Info", NotificationManager.IMPORTANCE_DEFAULT)
    ).forEach { manager.createNotificationChannel(it) }
  }

  override fun onNewToken(token: String) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    FirebaseFirestore.getInstance().collection("parents").document(uid)
      .update("fcmToken", token)
  }

  companion object {
    const val CRITICAL_CHANNEL = "safenest_critical"
    const val WARNING_CHANNEL = "safenest_warning"
    const val INFO_CHANNEL = "safenest_info"
    const val SOS_NOTIF_ID = 9999
  }
}

══════════════════════════════════════════════════════════════════
SECTION 6: ALL VIEWMODELS — COMPLETE IMPLEMENTATIONS
══════════════════════════════════════════════════════════════════

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/dashboard/DashboardViewModel.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@HiltViewModel
class DashboardViewModel @Inject constructor(
  private val repo: FirestoreRepository,
  private val dataStore: ParentDataStore,
  private val geocoder: NominatimGeocoder
) : ViewModel() {

  val liveStatus = repo.observeStatus()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChildStatus())

  val childProfile = repo.observeChildProfile()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Child())

  val unreadAlerts = repo.observeAlerts()
    .map { alerts -> alerts.count { !it.isRead } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val activeSosEvents = repo.observeSosEvents()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _currentAddress = MutableStateFlow("")
  val currentAddress = _currentAddress.asStateFlow()

  private val _todayStats = MutableStateFlow(TodayStats())
  val todayStats = _todayStats.asStateFlow()

  private val _timeline = MutableStateFlow<List<TimelineEvent>>(emptyList())
  val timeline = _timeline.asStateFlow()

  private val _isLoading = MutableStateFlow(true)
  val isLoading = _isLoading.asStateFlow()

  init {
    // Reverse geocode on location change
    viewModelScope.launch {
      liveStatus.collect { status ->
        if (status.latitude != 0.0 && status.longitude != 0.0) {
          val addr = geocoder.reverseGeocode(status.latitude, status.longitude)
          if (addr.isNotEmpty()) _currentAddress.value = addr
        }
      }
    }
    loadTodayData()
  }

  fun loadTodayData() {
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val todayStart = getStartOfDay()
        val now = System.currentTimeMillis()
        val todayStr = formatDate(todayStart)

        val usageDeferred = async { repo.getDailyUsage(todayStr) }
        val messagesDeferred = async {
          repo.getMessages(startDate = todayStart, limit = 500).first
        }
        val callsDeferred = async { repo.getCalls(limit = 100).first }

        val usage = usageDeferred.await()
        val messages = messagesDeferred.await()
        val calls = callsDeferred.await()

        _todayStats.value = TodayStats(
          screenTimeSeconds = usage.sumOf { it.totalSeconds },
          appsUsed = usage.size,
          messagesCount = messages.size,
          callsCount = calls.size,
          topApps = usage.sortedByDescending { it.totalSeconds }.take(3)
        )

        // Build timeline
        val locationHistory = repo.getLocationHistory(todayStart, now)
        buildTimeline(usage, messages, calls, locationHistory)

      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }

  private fun buildTimeline(
    sessions: List<UsageDaily>,
    messages: List<Message>,
    calls: List<Call>,
    locations: List<LocationPoint>
  ) {
    val events = mutableListOf<TimelineEvent>()

    // App sessions → timeline
    sessions.forEach { usage ->
      events.add(TimelineEvent(
        type = TimelineType.APP,
        timestamp = usage.lastUsed,
        title = "Used ${usage.appName}",
        subtitle = formatDuration(usage.totalSeconds) + " · ${usage.sessionsCount} sessions",
        packageName = usage.packageName,
        iconTint = Primary
      ))
    }

    // Message bursts → timeline
    messages.groupBy { msg ->
      (msg.timestamp / (30 * 60 * 1000)) // 30-min windows
    }.forEach { (_, msgs) ->
      val first = msgs.first()
      val platforms = msgs.map { it.platform }.distinct()
      events.add(TimelineEvent(
        type = TimelineType.MESSAGE,
        timestamp = first.timestamp,
        title = "${msgs.size} messages",
        subtitle = "${first.contactName} + ${msgs.map { it.contactName }.distinct().size - 1} others via ${platforms.joinToString(", ")}",
        iconTint = AccentTeal
      ))
    }

    // Calls → timeline
    calls.forEach { call ->
      events.add(TimelineEvent(
        type = TimelineType.CALL,
        timestamp = call.startTime,
        title = "${call.direction.capitalize()} call - ${call.contactName}",
        subtitle = formatCallDuration(call.durationSeconds),
        iconTint = SuccessGreen
      ))
    }

    // Location changes → timeline
    if (locations.size > 1) {
      var lastAddress = locations.first().address
      locations.forEach { point ->
        if (point.address != lastAddress && point.address.isNotEmpty()) {
          events.add(TimelineEvent(
            type = TimelineType.LOCATION,
            timestamp = point.timestamp,
            title = "Moved to ${point.address.take(40)}",
            subtitle = "Left: ${lastAddress.take(35)}",
            iconTint = AccentBlue
          ))
          lastAddress = point.address
        }
      }
    }

    _timeline.value = events.sortedByDescending { it.timestamp }
  }

  fun resolveSos(sosId: String) {
    viewModelScope.launch {
      try { repo.resolveSos(sosId) }
      catch (e: Exception) { FirebaseCrashlytics.getInstance().recordException(e) }
    }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/activity/ActivityViewModel.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@HiltViewModel
class ActivityViewModel @Inject constructor(
  private val repo: FirestoreRepository
) : ViewModel() {

  private val _selectedTimestamp = MutableStateFlow(System.currentTimeMillis())
  val selectedTimestamp = _selectedTimestamp.asStateFlow()

  private val _appUsageList = MutableStateFlow<List<UsageDaily>>(emptyList())
  val appUsageList = _appUsageList.asStateFlow()

  private val _hourlyData = MutableStateFlow<List<HourlyUsage>>(emptyList())
  val hourlyData = _hourlyData.asStateFlow()

  private val _totalSeconds = MutableStateFlow(0)
  val totalSeconds = _totalSeconds.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  private val _error = MutableStateFlow<String?>(null)
  val error = _error.asStateFlow()

  init { loadForDate(System.currentTimeMillis()) }

  fun selectDate(ts: Long) {
    _selectedTimestamp.value = ts
    loadForDate(ts)
  }

  private fun loadForDate(ts: Long) {
    viewModelScope.launch {
      _isLoading.value = true
      _error.value = null
      try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(ts))
        val start = getStartOfDay(ts)
        val end = start + 86400000L

        val usage = repo.getDailyUsage(date)
        val sessions = repo.getAppSessions(startDate = start, endDate = end, limit = 500)

        _appUsageList.value = usage
        _totalSeconds.value = usage.sumOf { it.totalSeconds }

        // Build 24-hour chart data
        val hourMap = (0..23).associateWith { 0L }.toMutableMap()
        sessions.forEach { session ->
          val cal = Calendar.getInstance().apply { timeInMillis = session.startTime }
          val hour = cal.get(Calendar.HOUR_OF_DAY)
          hourMap[hour] = (hourMap[hour] ?: 0L) + session.durationSeconds
        }
        _hourlyData.value = hourMap.map { (h, secs) ->
          HourlyUsage(
            hour = h,
            totalSeconds = secs.toInt(),
            dominantApp = sessions
              .filter { Calendar.getInstance().apply { timeInMillis = it.startTime }.get(Calendar.HOUR_OF_DAY) == h }
              .maxByOrNull { it.durationSeconds }?.packageName ?: ""
          )
        }.sortedBy { it.hour }

      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        _error.value = "Failed to load. Pull to refresh."
      } finally {
        _isLoading.value = false
      }
    }
  }

  // App detail: sessions + heatmap
  fun getAppSessions(packageName: String, startDate: Long, endDate: Long): Flow<List<AppSession>> =
    flow { emit(repo.getAppSessions(packageName, startDate, endDate, 200)) }
      .flowOn(Dispatchers.IO)

  fun buildHeatmap(sessions: List<AppSession>): Array<IntArray> {
    val heatmap = Array(7) { IntArray(24) }
    sessions.forEach { session ->
      val cal = Calendar.getInstance().apply { timeInMillis = session.startTime }
      val day = cal.get(Calendar.DAY_OF_WEEK) - 1
      val hour = cal.get(Calendar.HOUR_OF_DAY)
      if (day in 0..6 && hour in 0..23) {
        heatmap[day][hour] += session.durationSeconds
      }
    }
    return heatmap
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/location/LocationViewModel.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@HiltViewModel
class LocationViewModel @Inject constructor(
  private val repo: FirestoreRepository,
  private val geocoder: NominatimGeocoder
) : ViewModel() {

  val liveStatus = repo.observeStatus()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChildStatus())

  val geofences = repo.observeGeofences()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
  private val _locationHistory = MutableStateFlow<List<LocationPoint>>(emptyList())
  val locationHistory = _locationHistory.asStateFlow()

  private val _stops = MutableStateFlow<List<LocationStop>>(emptyList())
  val stops = _stops.asStateFlow()

  private val _totalDistanceKm = MutableStateFlow(0.0)
  val totalDistanceKm = _totalDistanceKm.asStateFlow()

  private val _currentAddress = MutableStateFlow("")
  val currentAddress = _currentAddress.asStateFlow()

  init {
    loadHistoryForDate(System.currentTimeMillis())
    viewModelScope.launch {
      liveStatus.collect { status ->
        if (status.latitude != 0.0) {
          val addr = geocoder.reverseGeocode(status.latitude, status.longitude)
          _currentAddress.value = addr
        }
      }
    }
  }

  fun selectDate(ts: Long) {
    _selectedDate.value = ts
    loadHistoryForDate(ts)
  }

  private fun loadHistoryForDate(ts: Long) {
    viewModelScope.launch {
      try {
        val start = getStartOfDay(ts)
        val end = start + 86400000L
        val history = repo.getLocationHistory(start, end)
        _locationHistory.value = history

        // Calculate distance
        var totalMeters = 0.0
        history.zipWithNext { a, b ->
          val results = FloatArray(1)
          android.location.Location.distanceBetween(
            a.latitude, a.longitude, b.latitude, b.longitude, results
          )
          totalMeters += results[0]
        }
        _totalDistanceKm.value = totalMeters / 1000.0

        // Detect stops
        _stops.value = detectStops(history)

      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  private fun detectStops(history: List<LocationPoint>): List<LocationStop> {
    if (history.size < 2) return emptyList()
    val stops = mutableListOf<LocationStop>()
    var stopLat = history.first().latitude
    var stopLng = history.first().longitude
    var stopStart = history.first()

    history.forEach { point ->
      val results = FloatArray(1)
      android.location.Location.distanceBetween(
        stopLat, stopLng, point.latitude, point.longitude, results
      )
      if (results[0] > 150) {
        val duration = point.timestamp - stopStart.timestamp
        if (duration > 5 * 60 * 1000) {
          stops.add(LocationStop(
            latitude = stopLat, longitude = stopLng,
            address = stopStart.address,
            arriveTime = stopStart.timestamp,
            leaveTime = point.timestamp,
            durationMinutes = (duration / 60000).toInt()
          ))
        }
        stopStart = point
        stopLat = point.latitude
        stopLng = point.longitude
      }
    }
    return stops
  }

  fun addGeofence(zone: GeofenceData) {
    viewModelScope.launch {
      try { repo.addGeofence(zone) }
      catch (e: Exception) { FirebaseCrashlytics.getInstance().recordException(e) }
    }
  }

  fun toggleGeofence(zoneId: String, active: Boolean) {
    viewModelScope.launch {
      repo.updateGeofence(zoneId, mapOf("isActive" to active))
    }
  }

  fun deleteGeofence(zoneId: String) {
    viewModelScope.launch { repo.deleteGeofence(zoneId) }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/alerts/AlertsViewModel.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@HiltViewModel
class AlertsViewModel @Inject constructor(
  private val repo: FirestoreRepository
) : ViewModel() {

  private val _severityFilter = MutableStateFlow<String?>(null)

  val allAlerts = repo.observeAlerts()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val filteredAlerts = combine(allAlerts, _severityFilter) { alerts, filter ->
    if (filter == null) alerts else alerts.filter { it.severity == filter }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val criticalCount = allAlerts.map { it.count { a -> a.severity == "critical" && !a.isRead } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
  val warningCount = allAlerts.map { it.count { a -> a.severity == "warning" && !a.isRead } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  fun setFilter(severity: String?) { _severityFilter.value = severity }

  fun dismissAlert(id: String) {
    viewModelScope.launch {
      try { repo.dismissAlert(id) }
      catch (e: Exception) { FirebaseCrashlytics.getInstance().recordException(e) }
    }
  }

  fun markRead(id: String) {
    viewModelScope.launch { repo.markAlertRead(id) }
  }

  fun blockContact(contactId: String) {
    viewModelScope.launch {
      try { repo.blockContact(contactId) }
      catch (e: Exception) { FirebaseCrashlytics.getInstance().recordException(e) }
    }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/messages/MessagesViewModel.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@HiltViewModel
class MessagesViewModel @Inject constructor(
  private val repo: FirestoreRepository
) : ViewModel() {

  private val _platform = MutableStateFlow<String?>(null)
  private val _messages = MutableStateFlow<List<Message>>(emptyList())
  val messages = _messages.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading = _isLoading.asStateFlow()

  private var lastDoc: DocumentSnapshot? = null
  private var hasMore = true

  init { loadMessages() }

  fun setPlatform(platform: String?) {
    _platform.value = platform
    lastDoc = null
    hasMore = true
    _messages.value = emptyList()
    loadMessages()
  }

  fun loadMessages() {
    if (!hasMore || _isLoading.value) return
    viewModelScope.launch {
      _isLoading.value = true
      try {
        val (msgs, lastDocument) = repo.getMessages(
          platform = _platform.value,
          startAfter = lastDoc,
          limit = 50
        )
        _messages.value = _messages.value + msgs
        lastDoc = lastDocument
        hasMore = msgs.size == 50
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun refresh() {
    lastDoc = null
    hasMore = true
    _messages.value = emptyList()
    loadMessages()
  }

  // Group messages by contact for display
  val groupedMessages = messages.map { msgs ->
    msgs.groupBy { it.contactId }
      .map { (contactId, contactMsgs) ->
        ContactMessageGroup(
          contactId = contactId,
          contactName = contactMsgs.first().contactName,
          platform = contactMsgs.first().platform,
          messages = contactMsgs,
          unread = contactMsgs.count { !it.isRead },
          lastMessage = contactMsgs.first()
        )
      }
      .sortedByDescending { it.lastMessage.timestamp }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

══════════════════════════════════════════════════════════════════
SECTION 7: KEY SCREEN IMPLEMENTATIONS
══════════════════════════════════════════════════════════════════

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/dashboard/DashboardScreen.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun DashboardScreen(
  viewModel: DashboardViewModel = hiltViewModel(),
  onNavigate: (String) -> Unit
) {
  val liveStatus by viewModel.liveStatus.collectAsState()
  val childProfile by viewModel.childProfile.collectAsState()
  val todayStats by viewModel.todayStats.collectAsState()
  val timeline by viewModel.timeline.collectAsState()
  val currentAddress by viewModel.currentAddress.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  val unreadAlerts by viewModel.unreadAlerts.collectAsState()

  val pullRefreshState = rememberPullToRefreshState()
  if (pullRefreshState.isRefreshing) {
    LaunchedEffect(true) {
      viewModel.loadTodayData()
      pullRefreshState.endRefresh()
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().nestedScroll(pullRefreshState.nestedScrollConnection),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Status card
      item {
        ChildStatusCard(
          childName = childProfile.name,
          avatar = childProfile.avatar,
          isOnline = liveStatus.online,
          lastSeen = liveStatus.lastSeen,
          address = currentAddress,
          batteryLevel = liveStatus.batteryLevel,
          batteryCharging = liveStatus.batteryCharging,
          networkType = liveStatus.networkType,
          wifiName = liveStatus.wifiName,
          currentApp = liveStatus.currentApp,
          onViewMap = { onNavigate(Screen.Location.route) }
        )
      }

      // Quick stats grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.PhoneAndroid,
              iconColor = AccentBlue,
              value = formatDuration(todayStats.screenTimeSeconds),
              label = "Screen Time",
              onClick = { onNavigate(Screen.AppUsage.route) }
            )
            QuickStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.Message,
              iconColor = AccentTeal,
              value = "${todayStats.messagesCount}",
              label = "Messages",
              onClick = { onNavigate(Screen.Sms.route) }
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.Phone,
              iconColor = SuccessGreen,
              value = "${todayStats.callsCount}",
              label = "Calls",
              onClick = { onNavigate(Screen.Calls.route) }
            )
            QuickStatCard(
              modifier = Modifier.weight(1f),
              icon = Icons.Default.Notifications,
              iconColor = if (unreadAlerts > 0) DangerRed else TextMuted,
              value = "$unreadAlerts",
              label = "Alerts",
              onClick = { onNavigate(Screen.Alerts.route) }
            )
          }
        }
      }

      // Today's timeline header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Today's Activity", style = MaterialTheme.typography.titleMedium,
            color = TextPrimary)
          Text(
            "Updated ${formatRelativeTime(System.currentTimeMillis())}",
            color = TextMuted, fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
          )
        }
      }

      // Loading skeleton
      if (isLoading) {
        items(5) { LoadingTimelineItem() }
      } else if (timeline.isEmpty()) {
        item {
          EmptyState(
            icon = Icons.Default.Timeline,
            title = "No activity yet today",
            subtitle = "Activity will appear here as your child uses their phone"
          )
        }
      } else {
        items(timeline.take(50), key = { it.timestamp }) { event ->
          TimelineEventCard(event = event)
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }

    PullToRefreshContainer(state = pullRefreshState, modifier = Modifier.align(Alignment.TopCenter))
  }
}

@Composable
fun ChildStatusCard(
  childName: String,
  avatar: String,
  isOnline: Boolean,
  lastSeen: Long,
  address: String,
  batteryLevel: Int,
  batteryCharging: Boolean,
  networkType: String,
  wifiName: String,
  currentApp: String,
  onViewMap: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Surface),
    border = BorderStroke(1.dp, if (isOnline) Primary.copy(0.4f) else BorderColor),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Child info row
      Row(verticalAlignment = Alignment.CenterVertically) {
        // Avatar
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Primary.copy(0.2f)),
          contentAlignment = Alignment.Center
        ) {
          Text(avatar.ifEmpty { "👦" }, fontSize = 24.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(childName.ifEmpty { "Child" }, color = TextPrimary,
            fontWeight = FontWeight.Bold, fontSize = 16.sp)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape)
              .background(if (isOnline) OnlineGreen else OfflineGrey))
            Spacer(Modifier.width(4.dp))
            Text(
              if (isOnline) "Online · $currentApp" else "Offline · ${formatRelativeTime(lastSeen)}",
              color = if (isOnline) OnlineGreen else OfflineGrey,
              fontSize = 12.sp
            )
          }
        }
        // Battery
        Column(horizontalAlignment = Alignment.End) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              if (batteryCharging) Icons.Default.BatteryCharging80 else Icons.Default.Battery4Bar,
              null, tint = when {
                batteryLevel > 50 -> SuccessGreen
                batteryLevel > 20 -> WarningAmber
                else -> DangerRed
              }, modifier = Modifier.size(16.dp)
            )
            Text("$batteryLevel%", color = TextSecondary, fontSize = 12.sp,
              fontFamily = FontFamily.Monospace)
          }
          Text(
            if (networkType == "wifi") "📶 $wifiName" else "📱 $networkType",
            color = TextMuted, fontSize = 11.sp
          )
        }
      }

      // Location row
      if (address.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = BorderColor)
        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.LocationOn, null, tint = AccentBlue, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text(
            address.take(50),
            color = TextSecondary, fontSize = 13.sp,
            modifier = Modifier.weight(1f),
            maxLines = 2
          )
          TextButton(onClick = onViewMap) {
            Text("Map →", color = AccentBlue, fontSize = 12.sp)
          }
        }
      }
    }
  }
}

@Composable
fun QuickStatCard(
  modifier: Modifier = Modifier,
  icon: ImageVector,
  iconColor: Color,
  value: String,
  label: String,
  onClick: () -> Unit
) {
  Card(
    modifier = modifier.clickable(onClick = onClick),
    colors = CardDefaults.cardColors(containerColor = Surface),
    border = BorderStroke(1.dp, BorderColor),
    shape = RoundedCornerShape(8.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
      Spacer(Modifier.height(8.dp))
      Text(value, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace)
      Text(label, color = TextMuted, fontSize = 12.sp)
    }
  }
}

@Composable
fun TimelineEventCard(event: TimelineEvent) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.Top
  ) {
    // Timeline line + dot
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier = Modifier
          .size(28.dp)
          .clip(CircleShape)
          .background(event.iconTint.copy(0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          when (event.type) {
            TimelineType.APP -> Icons.Default.PhoneAndroid
            TimelineType.MESSAGE -> Icons.Default.Message
            TimelineType.CALL -> Icons.Default.Phone
            TimelineType.LOCATION -> Icons.Default.LocationOn
            TimelineType.ALERT -> Icons.Default.Warning
            else -> Icons.Default.Circle
          },
          null, tint = event.iconTint, modifier = Modifier.size(14.dp)
        )
      }
      Box(modifier = Modifier.width(1.dp).height(8.dp).background(BorderColor))
    }
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(event.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
      Text(event.subtitle, color = TextSecondary, fontSize = 12.sp)
    }
    Text(
      formatTimeOnly(event.timestamp),
      color = TextMuted, fontSize = 11.sp,
      fontFamily = FontFamily.Monospace
    )
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/alerts/AlertsScreen.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun AlertsScreen(viewModel: AlertsViewModel = hiltViewModel()) {
  val filteredAlerts by viewModel.filteredAlerts.collectAsState()
  val criticalCount by viewModel.criticalCount.collectAsState()
  val warningCount by viewModel.warningCount.collectAsState()

  Column(modifier = Modifier.fillMaxSize().background(Background)) {
    // Summary chips
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      item {
        FilterChip(selected = true, onClick = { viewModel.setFilter(null) },
          label = { Text("All") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Surface2, selectedLabelColor = TextPrimary))
      }
      item {
        FilterChip(selected = false, onClick = { viewModel.setFilter("critical") },
          label = { Text("🔴 Critical $criticalCount") },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = DangerRed.copy(0.15f), labelColor = DangerRed))
      }
      item {
        FilterChip(selected = false, onClick = { viewModel.setFilter("warning") },
          label = { Text("🟡 Warning $warningCount") },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = WarningAmber.copy(0.15f), labelColor = WarningAmber))
      }
      item {
        FilterChip(selected = false, onClick = { viewModel.setFilter("info") },
          label = { Text("🔵 Info") },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = AccentBlue.copy(0.15f), labelColor = AccentBlue))
      }
    }

    if (filteredAlerts.isEmpty()) {
      EmptyState(
        icon = Icons.Default.CheckCircle,
        title = "All Clear",
        subtitle = "No alerts right now",
        iconTint = SuccessGreen,
        modifier = Modifier.fillMaxSize()
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(filteredAlerts, key = { it.id }) { alert ->
          AlertCard(
            alert = alert,
            onDismiss = { viewModel.dismissAlert(alert.id) },
            onMarkRead = { viewModel.markRead(alert.id) },
            onBlockContact = { viewModel.blockContact(it) }
          )
        }
      }
    }
  }
}

@Composable
fun AlertCard(
  alert: Alert,
  onDismiss: () -> Unit,
  onMarkRead: () -> Unit,
  onBlockContact: (String) -> Unit
) {
  val borderColor = when (alert.severity) {
    "critical" -> DangerRed
    "warning" -> WarningAmber
    else -> AccentBlue
  }
  var expanded by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable {
        expanded = !expanded
        if (!alert.isRead) onMarkRead()
      },
    colors = CardDefaults.cardColors(containerColor = Surface),
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, borderColor.copy(if (alert.isRead) 0.3f else 0.8f))
  ) {
    Row {
      // Severity color bar
      Box(
        modifier = Modifier
          .width(4.dp)
          .fillMaxHeight()
          .background(borderColor)
      )
      Column(modifier = Modifier.padding(12.dp).weight(1f)) {
        // Header row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Badge(containerColor = borderColor.copy(0.2f)) {
              Text(
                alert.severity.uppercase(),
                color = borderColor, fontSize = 9.sp,
                fontWeight = FontWeight.Bold
              )
            }
            if (!alert.isRead) {
              Spacer(Modifier.width(6.dp))
              Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(AccentBlue))
            }
          }
          Text(
            formatRelativeTime(alert.timestamp),
            color = TextMuted, fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
          )
        }
        Spacer(Modifier.height(4.dp))
        Text(alert.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(
          alert.description,
          color = TextSecondary, fontSize = 13.sp,
          maxLines = if (expanded) Int.MAX_VALUE else 2,
          overflow = if (expanded) TextOverflow.Visible else TextOverflow.Ellipsis
        )

        // Source
        if (alert.sourceApp.isNotEmpty()) {
          Spacer(Modifier.height(4.dp))
          Text(
            "via ${alert.sourceApp}",
            color = TextMuted, fontSize = 11.sp
          )
        }

        // Action buttons
        if (expanded) {
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onDismiss,
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
              border = BorderStroke(1.dp, BorderColor),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) { Text("Dismiss", fontSize = 12.sp) }

            val contactId = alert.sourceData["contactId"] as? String
            if (contactId != null) {
              Button(
                onClick = { onBlockContact(contactId) },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(0.15f),
                  contentColor = DangerRed),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
              ) { Text("Block Contact", fontSize = 12.sp) }
            }
          }
        }
      }
    }
  }
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE: presentation/controls/ControlsScreen.kt
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
@Composable
fun ControlsScreen(viewModel: ControlsViewModel = hiltViewModel()) {
  val commandState by viewModel.commandState.collectAsState()
  val lastMediaUrl by viewModel.lastMediaUrl.collectAsState()
  var showLockConfirm by remember { mutableStateOf(false) }
  var showAlertInput by remember { mutableStateOf(false) }
  var alertText by remember { mutableStateOf("") }
  var selectedDuration by remember { mutableStateOf(30) }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(Background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Command status banner
    item {
      CommandStatusBanner(
        state = commandState,
        mediaUrl = lastMediaUrl,
        onDismiss = viewModel::reset
      )
    }

    item {
      Text("Capture", color = TextSecondary, fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.Screenshot,
          iconColor = AccentBlue,
          title = "Screenshot",
          subtitle = "Capture screen now",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { viewModel.takeScreenshot() }
        )
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.CameraAlt,
          iconColor = PurpleAI,
          title = "Camera",
          subtitle = "Front/back photo",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { viewModel.captureCamera(false) }
        )
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.Mic,
          iconColor = AccentTeal,
          title = "Listen",
          subtitle = "Record ambient",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { viewModel.recordAmbient(selectedDuration) }
        )
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.Sync,
          iconColor = SuccessGreen,
          title = "Force Sync",
          subtitle = "Upload all data",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { viewModel.forceSync() }
        )
      }
    }

    item {
      Text("Device Control", color = TextSecondary, fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.Lock,
          iconColor = DangerRed,
          title = "Lock Device",
          subtitle = "Lock immediately",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { showLockConfirm = true }
        )
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.NotificationsActive,
          iconColor = WarningAmber,
          title = "Send Alert",
          subtitle = "Message child",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { showAlertInput = true }
        )
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.VolumeUp,
          iconColor = AccentTeal,
          title = "Play Sound",
          subtitle = "Find device",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { viewModel.playSound() }
        )
        RemoteControlCard(
          modifier = Modifier.weight(1f),
          icon = Icons.Default.LocationOn,
          iconColor = AccentBlue,
          title = "Update GPS",
          subtitle = "Refresh location",
          isLoading = commandState is CommandState.Sending || commandState is CommandState.Waiting,
          onClick = { viewModel.forceSync() }
        )
      }
    }

    // Last captured media
    lastMediaUrl?.let { url ->
      item {
        Text("Last Capture", color = TextSecondary, fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        AsyncImage(
          model = url,
          contentDescription = "Captured",
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).aspectRatio(16f/9f),
          contentScale = ContentScale.Crop
        )
      }
    }
  }

  // Dialogs
  if (showLockConfirm) {
    AlertDialog(
      containerColor = Surface,
      onDismissRequest = { showLockConfirm = false },
      icon = { Icon(Icons.Default.Lock, null, tint = DangerRed) },
      title = { Text("Lock Device?", color = TextPrimary) },
      text = { Text("The device will be locked immediately.", color = TextSecondary) },
      confirmButton = {
        Button(
          onClick = { viewModel.lockDevice(); showLockConfirm = false },
          colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
        ) { Text("Lock Now") }
      },
      dismissButton = {
        TextButton(onClick = { showLockConfirm = false }) { Text("Cancel", color = TextSecondary) }
      }
    )
  }

  if (showAlertInput) {
    AlertDialog(
      containerColor = Surface,
      onDismissRequest = { showAlertInput = false },
      title = { Text("Send Alert to Child", color = TextPrimary) },
      text = {
        Column {
          OutlinedTextField(
            value = alertText,
            onValueChange = { alertText = it },
            placeholder = { Text("Type your message...", color = TextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Primary, unfocusedBorderColor = BorderColor,
              focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
            )
          )
          Spacer(Modifier.height(8.dp))
          Text("Quick:", color = TextMuted, fontSize = 12.sp)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Come home", "Call me", "Stop using phone", "Where are you?")) { preset ->
              AssistChip(onClick = { alertText = preset },
                label = { Text(preset, fontSize = 12.sp) })
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { viewModel.sendAlert(alertText); showAlertInput = false; alertText = "" },
          enabled = alertText.isNotBlank(),
          colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) { Text("Send") }
      },
      dismissButton = {
        TextButton(onClick = { showAlertInput = false }) { Text("Cancel", color = TextSecondary) }
      }
    )
  }
}

@Composable
fun RemoteControlCard(
  modifier: Modifier = Modifier,
  icon: ImageVector,
  iconColor: Color,
  title: String,
  subtitle: String,
  isLoading: Boolean,
  onClick: () -> Unit
) {
  Card(
    modifier = modifier.clickable(enabled = !isLoading, onClick = onClick),
    colors = CardDefaults.cardColors(containerColor = Surface),
    border = BorderStroke(1.dp, BorderColor),
    shape = RoundedCornerShape(8.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp))
          .background(iconColor.copy(0.15f)),
        contentAlignment = Alignment.Center
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = iconColor, strokeWidth = 2.dp
          )
        } else {
          Icon(icon, null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
      }
      Spacer(Modifier.height(8.dp))
      Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
      Text(subtitle, color = TextMuted, fontSize = 11.sp)
    }
  }
}

@Composable
fun CommandStatusBanner(
  state: CommandState,
  mediaUrl: String?,
  onDismiss: () -> Unit
) {
  AnimatedVisibility(
    visible = state !is CommandState.Idle,
    enter = slideInVertically() + fadeIn(),
    exit = slideOutVertically() + fadeOut()
  ) {
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = when (state) {
        is CommandState.Done -> SuccessGreen.copy(0.15f)
        is CommandState.Failed -> DangerRed.copy(0.15f)
        else -> Surface2
      }),
      border = BorderStroke(1.dp, when (state) {
        is CommandState.Done -> SuccessGreen.copy(0.5f)
        is CommandState.Failed -> DangerRed.copy(0.5f)
        else -> BorderColor
      })
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        when (state) {
          is CommandState.Sending, is CommandState.Waiting ->
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
          is CommandState.Done ->
            Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
          is CommandState.Failed ->
            Icon(Icons.Default.Error, null, tint = DangerRed, modifier = Modifier.size(16.dp))
          else -> {}
        }
        Spacer(Modifier.width(8.dp))
        Text(
          when (state) {
            is CommandState.Sending -> "Sending command..."
            is CommandState.Waiting -> "Waiting for response..."
            is CommandState.Done -> "Command executed successfully"
            is CommandState.Failed -> "Failed: ${state.error}"
            else -> ""
          },
          color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
          Icon(Icons.Default.Close, null, tint = TextMuted, modifier = Modifier.size(14.dp))
        }
      }
    }
  }
}

══════════════════════════════════════════════════════════════════
SECTION 8: REUSABLE COMPONENTS
══════════════════════════════════════════════════════════════════

@Composable
fun EmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  iconTint: Color = TextMuted,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(icon, null, tint = iconTint.copy(0.5f), modifier = Modifier.size(64.dp))
    Spacer(Modifier.height(16.dp))
    Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(subtitle, color = TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
  }
}

@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier) {
  val shimmer = rememberInfiniteTransition()
  val alpha by shimmer.animateFloat(
    initialValue = 0.3f, targetValue = 0.7f,
    animationSpec = infiniteRepeatable(animation = tween(1000), repeatMode = RepeatMode.Reverse)
  )
  Box(modifier = modifier.clip(RoundedCornerShape(8.dp))
    .background(Surface2.copy(alpha = alpha)))
}

@Composable
fun LoadingTimelineItem() {
  Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
    LoadingSkeleton(modifier = Modifier.size(28.dp).clip(CircleShape))
    Spacer(Modifier.width(10.dp))
    Column {
      LoadingSkeleton(modifier = Modifier.height(14.dp).fillMaxWidth(0.6f))
      Spacer(Modifier.height(4.dp))
      LoadingSkeleton(modifier = Modifier.height(12.dp).fillMaxWidth(0.4f))
    }
  }
}

══════════════════════════════════════════════════════════════════
SECTION 9: COMPLETE build.gradle.kts + MANIFEST
══════════════════════════════════════════════════════════════════

build.gradle.kts (app level) — COMPLETE:

android {
  namespace = "com.safenest.parent"
  compileSdk = 34
  defaultConfig {
    applicationId = "com.safenest.parent"
    minSdk = 26
    targetSdk = 34
    versionCode = 1
    versionName = "1.0.0"
    buildConfigField("String", "FCM_SERVER_KEY", "\"${project.findProperty("FCM_SERVER_KEY") ?: ""}\"")
  }
  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
  buildFeatures { compose = true; buildConfig = true }
  composeOptions { kotlinCompilerExtensionVersion = "1.5.8" }
}

dependencies {
  // Firebase
  implementation(platform("com.google.firebase:firebase-bom:32.7.4"))
  implementation("com.google.firebase:firebase-auth-ktx")
  implementation("com.google.firebase:firebase-firestore-ktx")
  implementation("com.google.firebase:firebase-database-ktx")
  implementation("com.google.firebase:firebase-storage-ktx")
  implementation("com.google.firebase:firebase-messaging-ktx")
  implementation("com.google.firebase:firebase-crashlytics-ktx")
  implementation("com.google.firebase:firebase-analytics-ktx")

  // Coroutines
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

  // Compose
  implementation(platform("androidx.compose:compose-bom:2024.02.00"))
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-extended")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.activity:activity-compose:1.8.2")

  // Hilt
  implementation("com.google.dagger:hilt-android:2.50")
  ksp("com.google.dagger:hilt-compiler:2.50")
  implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

  // Navigation
  implementation("androidx.navigation:navigation-compose:2.7.6")

  // Lifecycle
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

  // Room (local cache)
  implementation("androidx.room:room-runtime:2.6.1")
  implementation("androidx.room:room-ktx:2.6.1")
  ksp("androidx.room:room-compiler:2.6.1")

  // DataStore
  implementation("androidx.datastore:datastore-preferences:1.0.0")

  // Maps (FREE)
  implementation("org.osmdroid:osmdroid-android:6.1.17")

  // Charts (FREE)
  implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

  // Image loading (FREE)
  implementation("io.coil-kt:coil-compose:2.5.0")

  // Video player (FREE)
  implementation("androidx.media3:media3-exoplayer:1.2.1")
  implementation("androidx.media3:media3-ui:1.2.1")

  // HTTP (for FCM + geocoding)
  implementation("com.squareup.okhttp3:okhttp:4.12.0")
  implementation("com.google.code.gson:gson:2.10.1")

  // Biometric
  implementation("androidx.biometric:biometric:1.1.0")

  // Core
  implementation("androidx.core:core-ktx:1.12.0")

  // WorkManager
  implementation("androidx.work:work-runtime-ktx:2.9.0")
}

AndroidManifest.xml:
  <uses-permission android:name="android.permission.INTERNET"/>
  <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>
  <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
  <uses-permission android:name="android.permission.USE_BIOMETRIC"/>
  <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED"/>
  <uses-permission android:name="android.permission.VIBRATE"/>
  <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28"/>
  <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32"/>

  Application:
    android:name=".SafeNestParentApp"
    android:allowBackup="false"
    android:usesCleartextTraffic="false"

  Activities:
    MainActivity (launcher, MAIN + LAUNCHER)

  Services:
    ParentFCMService (MESSAGING_EVENT)

  network_security_config.xml:
    Allow cleartext for tile.openstreetmap.org and nominatim.openstreetmap.org

══════════════════════════════════════════════════════════════════
SECTION 10: UTILITY FUNCTIONS
══════════════════════════════════════════════════════════════════

FILE: utils/FormatUtils.kt — COMPLETE:

fun formatDuration(seconds: Int): String {
  return when {
    seconds < 60 -> "${seconds}s"
    seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
    else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
  }
}

fun formatRelativeTime(timestamp: Long): String {
  val diff = System.currentTimeMillis() - timestamp
  return when {
    diff < 60_000 -> "Just now"
    diff < 3600_000 -> "${diff / 60_000}m ago"
    diff < 86400_000 -> "${diff / 3600_000}h ago"
    else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
  }
}

fun formatTimeOnly(timestamp: Long): String =
  SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))

fun formatDate(timestamp: Long): String =
  SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(timestamp))

fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long {
  val cal = Calendar.getInstance()
  cal.timeInMillis = timestamp
  cal.set(Calendar.HOUR_OF_DAY, 0)
  cal.set(Calendar.MINUTE, 0)
  cal.set(Calendar.SECOND, 0)
  cal.set(Calendar.MILLISECOND, 0)
  return cal.timeInMillis
}

fun formatCallDuration(seconds: Int): String {
  return if (seconds < 60) "${seconds}s" else "${seconds / 60}min ${seconds % 60}s"
}

FILE: utils/PdfGenerator.kt (Export report):

fun generateReportPdf(context: Context, report: DailyReport, childName: String): File {
  val pdfDocument = android.graphics.pdf.PdfDocument()
  val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
  val page = pdfDocument.startPage(pageInfo)
  val canvas = page.canvas
  val paint = android.graphics.Paint()

  // Title
  paint.textSize = 24f
  paint.color = android.graphics.Color.BLACK
  canvas.drawText("SafeNest Report — $childName", 40f, 60f, paint)

  // Date
  paint.textSize = 14f
  paint.color = android.graphics.Color.GRAY
  canvas.drawText(report.date, 40f, 90f, paint)

  // Stats
  paint.textSize = 16f
  paint.color = android.graphics.Color.BLACK
  var yPos = 130f
  val stats = listOf(
    "Wellness Score: ${report.wellnessScore}/100",
    "Screen Time: ${formatDuration(report.totalScreenSeconds)}",
    "Messages: ${report.totalMessages}",
    "Calls: ${report.totalCalls}",
    "Alerts: ${report.totalAlerts}",
    "Sites Visited: ${report.sitesVisited}"
  )
  stats.forEach { stat ->
    canvas.drawText(stat, 40f, yPos, paint)
    yPos += 30f
  }

  // AI Summary
  if (report.aiSummary.isNotEmpty()) {
    yPos += 20f
    paint.textSize = 14f
    paint.color = android.graphics.Color.DKGRAY
    canvas.drawText("Summary:", 40f, yPos, paint)
    yPos += 25f
    // Word wrap the summary
    val words = report.aiSummary.split(" ")
    var line = ""
    words.forEach { word ->
      if ((line + word).length > 70) {
        canvas.drawText(line, 40f, yPos, paint)
        yPos += 22f
        line = "$word "
      } else line += "$word "
    }
    if (line.isNotEmpty()) canvas.drawText(line, 40f, yPos, paint)
  }

  pdfDocument.finishPage(page)

  val file = File(context.getExternalFilesDir(null), "SafeNest_${report.date}.pdf")
  pdfDocument.writeTo(file.outputStream())
  pdfDocument.close()
  return file
}

══════════════════════════════════════════════════════════════════
SECTION 11: COMPLETE BUILD ORDER
══════════════════════════════════════════════════════════════════

PHASE 1 — Foundation:
  Step 1: build.gradle.kts + libs.versions.toml + settings.gradle.kts
  Step 2: SafeNestParentApp.kt + MainActivity.kt + AndroidManifest.xml
  Step 3: Color.kt + Typography.kt + Theme.kt + Shape.kt
  Step 4: AppModule.kt + FirebaseModule.kt + DatabaseModule.kt (Hilt)
  Step 5: All data models (20+ data classes with toMap/fromDocument)
  Step 6: FirebaseManager.kt + FirestoreRepository.kt
  Step 7: FcmRepository.kt + StorageRepository.kt
  Step 8: ParentDataStore.kt + ParentDatabase.kt (Room cache)

PHASE 2 — Navigation + Auth:
  Step 9: SafeNestSidebar.kt (complete sidebar with all menu items)
  Step 10: SafeNestNavGraph.kt (all routes registered)
  Step 11: LoginScreen.kt + SignupScreen.kt + AuthViewModel.kt
  Step 12: SetupScreen.kt + PairingScreen.kt + SetupViewModel.kt
  Step 13: SafeNestTopBar.kt (hamburger + online pill + alerts bell)

PHASE 3 — Core Screens:
  Step 14: DashboardScreen.kt + DashboardViewModel.kt (real Firebase)
  Step 15: OsmMapComposable.kt (free maps) + NominatimGeocoder.kt
  Step 16: LocationScreen.kt + LocationViewModel.kt (live Realtime DB)
  Step 17: LocationHistoryScreen.kt (date picker + route playback)
  Step 18: AlertsScreen.kt + AlertsViewModel.kt (real-time listener)
  Step 19: ActivityScreen.kt + ActivityViewModel.kt (MPAndroidChart)

PHASE 4 — Communication Screens:
  Step 20: MessagesScreen.kt (grouped by contact, all platforms)
  Step 21: ConversationScreen.kt (chat bubbles, AI flags)
  Step 22: CallsScreen.kt + CallsViewModel.kt (paginated)
  Step 23: SocialAppScreen.kt (reusable for WhatsApp/Instagram/etc x10)
  Step 24: BrowserHistoryScreen.kt + SearchHistoryScreen.kt

PHASE 5 — Management Screens:
  Step 25: AppUsageScreen.kt (24h chart + app list + detail + heatmap)
  Step 26: AppLimitsScreen.kt + SchedulesScreen.kt + RulesViewModel.kt
  Step 27: ControlsScreen.kt + ControlsViewModel.kt (all 12 commands)
  Step 28: MediaVaultScreen.kt (photos/videos/audio/screenshots)
  Step 29: GeofenceManagerScreen.kt (OSMDroid + add/edit/delete zones)

PHASE 6 — Remaining Screens:
  Step 30: ReportsScreen.kt (WellnessGauge + all charts + PDF export)
  Step 31: AlertsScreen.kt + KeywordManagerScreen.kt
  Step 32: DeviceInfoScreen.kt (battery chart + app list)
  Step 33: FamilyChatScreen.kt + SosCenterScreen.kt + ChatViewModel.kt
  Step 34: SettingsScreen.kt + ChildProfileScreen.kt

PHASE 7 — System:
  Step 35: ParentFCMService.kt (receive alerts + SOS from child)
  Step 36: BackgroundSyncWorker.kt (cache alerts/messages in Room)
  Step 37: SosAlertOverlay.kt (full-screen SOS interrupt)
  Step 38: All reusable components (EmptyState, LoadingSkeleton, etc)

PHASE 8 — Polish:
  Step 39: All loading skeletons (every data screen)
  Step 40: All empty states (every screen when no data)
  Step 41: Error states + retry buttons everywhere
  Step 42: Offline mode (show cached data from Room when no network)
  Step 43: Pull-to-refresh on every list screen
  Step 44: Pagination (load more) on messages, calls, web history

PHASE 9 — Testing:
  Step 45: End-to-end test with child app sending data
  Step 46: Verify all 20 sidebar items navigate correctly
  Step 47: Verify all 12 remote commands work
  Step 48: Verify live location updates on map
  Step 49: Verify SOS full-screen alert works
  Step 50: Build release APK, test on real device

══════════════════════════════════════════════════════════════════
FINAL RULES — ZERO TOLERANCE
══════════════════════════════════════════════════════════════════

1. SIDEBAR must have ALL menu items from the structure above
2. Every screen must load from Firebase — ZERO hardcoded data
3. Every list must have: loading skeleton + empty state + pull-refresh
4. All charts use MPAndroidChart with real data — ZERO static charts
5. Map uses OSMDroid — ZERO Google Maps (no API key needed)
6. Geocoding uses Android Geocoder + Nominatim fallback — ZERO Google Geocoding API
7. All images load from Firebase Storage URL via Coil — ZERO placeholder images
8. All timestamps shown in Roboto Mono font
9. Dark theme: Background #0D1117, Surface #161B22 EVERYWHERE
10. Every ViewModel uses StateFlow — ZERO LiveData

START: Phase 1, Step 1 — build.gradle.kts.
Write COMPLETE Kotlin code. No TODOs. No placeholders.
Zero demo data. Real Firebase everywhere.
After each step: tell me exactly what to test.
GO.
```
