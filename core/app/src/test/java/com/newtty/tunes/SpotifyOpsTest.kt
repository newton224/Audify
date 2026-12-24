// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes

import com.newtty.tunes.data.spotify.SpotifyOps
import org.junit.Assert.assertEquals
import org.junit.Test

class SpotifyOpsTest {
    @Test
    fun bundleUrlsReturnsFullMatchesWithoutAssumingCaptureGroups() {
        val first = "https://open.spotifycdn.com/cdn/build/web-player/app-one.js"
        val second = "https://open.spotifycdn.com/cdn/build/web-player/app-two.js"
        val html = "<script src=\"$first\"></script><script src=\"$second\"></script>"

        assertEquals(listOf(first, second), SpotifyOps.bundleUrls(html))
    }
}
