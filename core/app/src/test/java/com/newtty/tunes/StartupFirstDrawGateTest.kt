// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes

import org.junit.Assert.assertEquals
import org.junit.Test

class StartupFirstDrawGateTest {
    @Test
    fun prewarmWaitsForFirstDrawAndRunsOnlyOnce() {
        var prewarmCalls = 0
        val gate = StartupFirstDrawGate { prewarmCalls++ }

        assertEquals(0, prewarmCalls)
        gate.onFirstDrawn()
        assertEquals(1, prewarmCalls)
        gate.onFirstDrawn()
        assertEquals(1, prewarmCalls)
    }
}
