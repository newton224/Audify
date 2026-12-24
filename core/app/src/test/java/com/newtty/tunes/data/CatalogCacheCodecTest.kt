package com.newtty.tunes.data

import com.newtty.tunes.data.model.HomeShelf
import com.newtty.tunes.data.model.ArtistPage
import com.newtty.tunes.data.model.LibraryPage
import com.newtty.tunes.data.model.MoodGenre
import com.newtty.tunes.data.model.MoodGenreSection
import com.newtty.tunes.data.model.ShelfItem
import com.newtty.tunes.data.model.Song
import com.newtty.tunes.data.model.SubscriptionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogCacheCodecTest {
    @Test
    fun roundTripsHomeShelvesAndPlayableTrackIdentity() {
        val source = listOf(HomeShelf(
            title = "Made for you",
            subtitle = "Personalised mixes",
            items = listOf(ShelfItem("Track", "Artist", "https://img", "video-1", null)),
        ))
        val restored = CatalogCacheCodec.readShelves(CatalogCacheCodec.shelves(source))
        assertEquals(source, restored)
    }

    @Test
    fun roundTripsExploreCategoriesAndLibraryContent() {
        val moods = listOf(MoodGenreSection("Moods", listOf(
            MoodGenre("Focus", "browse-focus", "params", "https://cover", 0xFF112233),
        )))
        assertEquals(moods, CatalogCacheCodec.readMoods(CatalogCacheCodec.moods(moods)))

        val library = LibraryPage(
            likedSongs = listOf(Song("liked-1", "Liked", "Artist", "https://cover", feedbackToken = "feedback-1")),
            librarySongs = listOf(Song("saved-1", "Saved", "Artist", null)),
            shelves = listOf(HomeShelf("Playlists", listOf(ShelfItem("Mix", "", null, null, "VLmix")))),
            likedContinuation = "must-not-persist",
        )
        val restored = CatalogCacheCodec.readLibrary(CatalogCacheCodec.library(library))
        assertEquals(library.likedSongs, restored.likedSongs)
        assertEquals(library.librarySongs, restored.librarySongs)
        assertEquals(library.shelves, restored.shelves)
        assertNull(restored.likedContinuation)
    }

    @Test
    fun roundTripsArtistProfileAndSearchSuggestions() {
        val artist = ArtistPage(
            songs = listOf(Song("artist-track", "Track", "Artist", "https://cover")),
            moreSongsBrowseId = "browse-more",
            sections = listOf(HomeShelf("Albums", listOf(ShelfItem("Album", "2026", null, null, "browse-album")))),
            thumbnailUrl = "https://artist-image",
            name = "Artist",
            description = "Artist biography",
            subscriberCountText = "1M subscribers",
            monthlyListenerCount = "2M monthly listeners",
            subscription = SubscriptionState("channel-id", true),
        )
        val restored = CatalogCacheCodec.readArtist(CatalogCacheCodec.artist(artist))
        assertEquals(artist, restored.copy(radio = null, shuffle = null))

        val suggestions = listOf("artist", "artist song", "artist album")
        assertEquals(suggestions, CatalogCacheCodec.readStrings(CatalogCacheCodec.strings(suggestions)))
    }
}
