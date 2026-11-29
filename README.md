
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


