package com.example.edutrack

import com.example.edutrack.util.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsCalculatorTest {
    @Test fun streak_countsBackFromToday() {
        assertEquals(3, StatsCalculator.currentStreak(setOf(8L, 9L, 10L, 4L), today = 10L))
    }

    @Test fun streak_survivesUntilMidnight() {
        assertEquals(2, StatsCalculator.currentStreak(setOf(8L, 9L), today = 10L))
    }

    @Test fun streak_brokenWhenGapIsTwoDays() {
        assertEquals(0, StatsCalculator.currentStreak(setOf(5L), today = 10L))
    }

    @Test fun longestStreak_findsBestRun() {
        assertEquals(4, StatsCalculator.longestStreak(setOf(1L, 2L, 3L, 4L, 8L, 9L)))
    }

    @Test fun level_progressesWithXp() {
        assertEquals(1, StatsCalculator.levelFor(0).level)
        assertEquals(2, StatsCalculator.levelFor(100).level)
        assertEquals(3, StatsCalculator.levelFor(250).level)
    }

    @Test fun heatLevel_buckets() {
        assertEquals(0, StatsCalculator.heatLevel(0))
        assertEquals(2, StatsCalculator.heatLevel(45))
        assertEquals(4, StatsCalculator.heatLevel(300))
    }
}
