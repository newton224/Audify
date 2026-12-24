package com.newtty.tunes

import com.newtty.tunes.data.settings.shouldRecordSearchHistory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchHistoryPrivacyTest {
    @Test
    fun searchHistoryIsRecordedOnlyOutsideIncognitoMode() {
        assertTrue(shouldRecordSearchHistory(incognitoMode = false))
        assertFalse(shouldRecordSearchHistory(incognitoMode = true))
    }
}
