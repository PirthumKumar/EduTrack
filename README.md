<<<<<<< HEAD
# EduTrack — Study Progress Tracker (IBM4203 Coursework #3)

Kotlin · Jetpack Compose · Material 3 · MVVM (ViewModel + StateFlow) · Room · Navigation Compose

## How to run
1. Android Studio Koala (2024.1) or newer, JDK 17.
2. `File ▸ Open…` the `EduTrack` folder and let Gradle sync (it downloads Gradle 8.7 from `gradle-wrapper.properties`).
3. Run on an emulator / device with Android 8.0+ (API 26+).
4. On first launch tap **Load sample data** on the dashboard to see every screen populated.

## Required screens (all implemented)
| Brief requirement | File |
|---|---|
| Home / Dashboard | `ui/screens/DashboardScreen.kt` + `DashboardViewModel` |
| Add / Edit Study Session (validated) | `SessionFormScreen.kt` + `SessionFormViewModel` |
| Session History (filter by subject / date range) | `HistoryScreen.kt` + `HistoryViewModel` |
| Session Detail (edit / delete, nav args) | `SessionDetailScreen.kt` + `DetailViewModel` |
| Subject Manager (name, colour tag, weekly goal, Room CRUD) | `SubjectsScreen.kt` + `SubjectsViewModel` |
| Progress / Stats (bars, weekly totals, streaks) | `StatsScreen.kt` + `StatsViewModel` (Room aggregate queries) |

## Technical requirements checklist
- **MVVM**: UI → ViewModel (`StateFlow`) → `EduRepository` → DAOs → Room.
- **Room**: entities `Subject`, `StudySession` (FK, CASCADE delete, indices), `SessionWithSubject` relation, 2 DAOs, `EduDatabase`.
- **Navigation**: `NavHost` with `session_form/{sessionId}` and `session_detail/{sessionId}` (Long args), bottom tabs with saved state.
- **Validation**: empty fields, numeric parsing, ranges, future dates, duplicate subject names, max lengths — inline error messages.
- **Feedback**: Snackbar for every create / update / delete.
- **State hoisting**: stateless composables, state lives in ViewModels.

## Unique / advanced features (beyond the brief)
1. **Focus Timer** – Pomodoro-style countdown (activity-scoped ViewModel keeps running between tabs); finishing logs a session automatically; confetti celebration.
2. **XP & levels** – every session earns XP; 8 level titles (“Curious Cub” → “Legend of Learning”).
3. **Streaks** – current & longest streak, flame chip.
4. **Focus rating** – 1–5 star self-rating per session; average shown in stats.
5. **Consistency heat-map** – 12-week GitHub-style grid.
6. **Achievements** – 8 unlockable badges with live progress bars.
7. **Aurora design system** – animated aurora background, glassmorphism cards, gradient progress rings, floating morphing nav bar, Aurora Night / Day theme toggle (persisted), animated screen transitions.
8. **Sample-data loader** for instant demos.

## Database design (ER)
```
Subject (1) ───────< (N) StudySession
 id PK                    id PK
 name                     subjectId FK → Subject.id (ON DELETE CASCADE)
 colorArgb                durationMinutes
 weeklyGoalHours          epochDay          (LocalDate.toEpochDay)
 createdAt                notes
                          focusRating (1..5)
                          fromTimer (bool)
                          createdAt
```

## Package layout
```
com.example.edutrack
├─ data/        Entities, DAOs, EduDatabase, EduRepository
├─ viewmodel/   Dashboard, SessionForm, History, Detail, Subjects, Stats, Timer + factory
├─ ui/
│  ├─ theme/       Aurora colour schemes, typography, shapes
│  ├─ components/  GlassCard, ProgressRing, charts, heat-map, confetti, date pickers
│  ├─ screens/     7 screens
│  └─ EduTrackRoot.kt   NavHost, Scaffold, glass nav bar, Snackbar host
└─ util/        formatters, StatsCalculator (pure Kotlin, unit-tested), ThemePrefs
```

## Unit tests
`app/src/test/.../StatsCalculatorTest.kt` — streaks, levels, heat buckets. Run with `./gradlew test`.

## Suggested manual test cases (for the Testing Notes section)
| # | Action | Expected |
|---|---|---|
| 1 | Save session with no subject / empty duration | Inline errors, nothing saved |
| 2 | Duration `abc`, `0`, `2000` | “whole number”, “at least 1”, “1440” errors |
| 3 | Pick a future date | “Date can't be in the future” |
| 4 | Add subject with duplicate name / goal `0` | Error messages |
| 5 | Delete subject | Confirm dialog; its sessions disappear |
| 6 | Filter history by subject + date range | List and totals update live |
| 7 | Edit session from Detail | Form pre-filled; Snackbar “updated” |
| 8 | Timer: choose “1 min (test)”, start, wait | Session auto-saved, confetti, XP |
| 9 | Rotate device / kill & reopen | Data persists (Room) |
| 10 | Toggle theme, reopen app | Choice remembered |

## Demo video checklist (≈5 min, brief section "Presentation & Demo")
1. Show the project structure in Android Studio with `com.example.edutrack` fully expanded (data / viewmodel / ui / util).
2. Run the app → Dashboard → *Load sample data*.
3. Add Session: trigger validation errors, then save → Snackbar.
4. History: subject chip + date range → open Detail → Edit → Delete (confirm).
5. Subject Manager: add (colour + goal), show validation, edit, delete with cascade warning.
6. Stats: weekly chart, heat-map, achievements. Toggle light/dark.
7. Focus Timer: choose “1 min (test)”, start, show confetti + new session in History.
8. Open `TimerViewModel.kt` (or `SessionFormViewModel.kt`) and explain one major feature’s code; mention MVVM + Room + Navigation arguments.
=======
# EduTrack
>>>>>>> 594fbe258df961170272d2f237bbb260372ebf93
