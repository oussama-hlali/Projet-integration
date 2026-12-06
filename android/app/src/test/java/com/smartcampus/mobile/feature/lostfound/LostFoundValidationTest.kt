package com.smartcampus.mobile.feature.lostfound

import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.model.dto.LostFoundItemDto
import com.smartcampus.mobile.core.util.MAX_PHOTO_CHARS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LostFoundValidationTest {

    private val userId = "u1"

    @Test
    fun validInputHasNoError() {
        assertNull(lostFoundInputError("Wallet", userId, "LOST", null))
    }

    @Test
    fun titleIsRequired() {
        assertEquals(R.string.lostfound_title_required, lostFoundInputError("  ", userId, "LOST", null))
    }

    @Test
    fun reporterIsRequired() {
        assertEquals(R.string.error_session_missing, lostFoundInputError("Wallet", "", "LOST", null))
    }

    @Test
    fun onlyLostAndFoundAreAllowedOnCreate() {
        assertEquals(
            R.string.lostfound_status_invalid,
            lostFoundInputError("Wallet", userId, "CLAIMED", null)
        )
    }

    @Test
    fun oversizedPhotoIsRejected() {
        assertEquals(
            R.string.error_photo_too_large,
            lostFoundInputError(
                "Wallet",
                userId,
                "FOUND",
                "A".repeat(MAX_PHOTO_CHARS + 1),
            )
        )
    }

    @Test
    fun mappingKeepsPhotoAndReactions() {
        val ui = LostFoundItemDto(
            id = "lf1",
            title = "Wallet",
            photoData = "YWJj",
            reactionUserIds = listOf("a", "b"),
        ).toUi()

        assertEquals("Wallet", ui.title)
        assertEquals("YWJj", ui.photoData)
        assertEquals(2, ui.reactions)
    }
}
