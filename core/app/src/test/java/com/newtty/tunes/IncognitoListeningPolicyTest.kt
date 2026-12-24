// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes

import com.newtty.tunes.data.stats.shouldRecordListeningSample
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IncognitoListeningPolicyTest {
    @Test
    fun normalPlaybackIsRecorded() {
        assertTrue(shouldRecordListeningSample(incognitoMode = false))
    }

    @Test
    fun privatePlaybackIsNeverRecorded() {
        assertFalse(shouldRecordListeningSample(incognitoMode = true))
    }
}
