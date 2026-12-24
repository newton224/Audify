// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes

import com.newtty.tunes.data.settings.HomeProvider
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeProviderTest {
    @Test
    fun missingOrUnknownStoredProviderDefaultsToYouTubeMusic() {
        assertEquals(HomeProvider.YOUTUBE, HomeProvider.fromStored(null))
        assertEquals(HomeProvider.YOUTUBE, HomeProvider.fromStored("unknown"))
    }

    @Test
    fun storedProviderRestoresSpotifySelection() {
        assertEquals(HomeProvider.SPOTIFY, HomeProvider.fromStored("SPOTIFY"))
    }
}
