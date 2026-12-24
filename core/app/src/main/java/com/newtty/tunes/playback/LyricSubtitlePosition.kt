// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes.playback

/** Maps the raw Media3 position onto the user-adjusted lyric timeline. */
internal fun adjustedLyricSubtitlePosition(positionMs: Long, offsetMs: Int): Long =
    (positionMs - offsetMs.toLong()).coerceAtLeast(0L)
