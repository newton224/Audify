// Copyright (c) 2026 Sachit. All rights reserved.
// Project: NEWTTY
package com.newtty.tunes

import com.newtty.tunes.download.DownloadFileCheckCandidate
import com.newtty.tunes.download.DownloadFileCheckState
import com.newtty.tunes.download.hasReadableFileHeader
import com.newtty.tunes.download.isDownloadStorageCapacityFailure
import com.newtty.tunes.download.selectDownloadFileCheckBatch
import java.io.ByteArrayInputStream
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadVerificationTest {

    @Test
    fun `storage exhaustion is distinguished from network and format failures`() {
        assertTrue(isDownloadStorageCapacityFailure(IOException("No space left on device")))
        assertTrue(isDownloadStorageCapacityFailure(IOException("write failed", IOException("ENOSPC"))))
        assertFalse(isDownloadStorageCapacityFailure(IOException("Network is unreachable")))
        assertFalse(isDownloadStorageCapacityFailure(IllegalArgumentException("Unsupported MIME type audio/webm")))
    }

    @Test
    fun `file check requires a readable nonempty header`() {
        assertTrue(hasReadableFileHeader(ByteArrayInputStream(byteArrayOf(0x49, 0x44, 0x33))))
        assertFalse(hasReadableFileHeader(ByteArrayInputStream(byteArrayOf())))
    }

    @Test
    fun `batch prioritises unchecked files and deduplicates uri aliases`() {
        val candidates = listOf(
            DownloadFileCheckCandidate("checked-late", DownloadFileCheckState.AVAILABLE, 300L),
            DownloadFileCheckCandidate("unchecked", DownloadFileCheckState.UNCHECKED, null),
            DownloadFileCheckCandidate("checked-old", DownloadFileCheckState.UNAVAILABLE, 100L),
            DownloadFileCheckCandidate("unchecked", DownloadFileCheckState.UNCHECKED, null),
        )

        val batch = selectDownloadFileCheckBatch(candidates, limit = 2)

        assertEquals(listOf("unchecked", "checked-old"), batch.map { it.uri })
    }

    @Test
    fun `batch limit is respected and nonpositive limits do no work`() {
        val candidates = (1..4).map {
            DownloadFileCheckCandidate("uri-$it", DownloadFileCheckState.UNCHECKED, null)
        }

        assertEquals(3, selectDownloadFileCheckBatch(candidates, limit = 3).size)
        assertTrue(selectDownloadFileCheckBatch(candidates, limit = 0).isEmpty())
    }
}
