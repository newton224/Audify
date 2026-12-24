// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes

import com.newtty.tunes.ui.replay.formatMemberSince
import com.newtty.tunes.ui.replay.resolveMemberSinceMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.YearMonth

class ReplayMemberSinceTest {
    @Test
    fun savedMembershipMonthSurvivesAHistoryWindowStartingLater() {
        assertEquals(
            YearMonth.of(2020, 9),
            resolveMemberSinceMonth("2020-09", YearMonth.of(2023, 12)),
        )
    }

    @Test
    fun legacyInstallUsesItsEarliestAvailableMonth() {
        assertEquals(
            YearMonth.of(2023, 12),
            resolveMemberSinceMonth(null, YearMonth.of(2023, 12)),
        )
    }

    @Test
    fun invalidSavedValueFallsBackWithoutInventingADate() {
        assertEquals(
            YearMonth.of(2022, 4),
            resolveMemberSinceMonth("not-a-month", YearMonth.of(2022, 4)),
        )
        assertNull(resolveMemberSinceMonth("not-a-month", null))
    }

    @Test
    fun labelUsesStableMonthAndYearFormatting() {
        assertEquals("09/20", formatMemberSince(YearMonth.of(2020, 9)))
    }
}
