// Adapted from Audire (https://github.com/alexmercerind/audire), GPL-3.0-only.
// Original work: Audire contributors; see THIRD_PARTY_NOTICES.md.
package com.newtty.tunes.recognition.repository

import com.newtty.tunes.recognition.models.Music

abstract class IdentifyRepository {
    abstract suspend fun identify(duration: Int, data: ByteArray): Music?
}
