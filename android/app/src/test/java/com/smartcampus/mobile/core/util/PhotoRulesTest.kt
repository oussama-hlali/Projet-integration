package com.smartcampus.mobile.core.util

import com.smartcampus.mobile.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tests JVM simples : aucune classe Android n'est chargée ici. */
class PhotoRulesTest {

    @Test
    fun smallPhotoKeepsItsSize() {
        assertEquals(1.0, scaleFactor(800, 600), 0.0001)
    }

    @Test
    fun largePhotoIsReducedToMaxSide() {
        assertEquals(MAX_PHOTO_SIDE / 4000.0, scaleFactor(4000, 3000), 0.0001)
    }

    @Test
    fun missingPhotoIsRejected() {
        assertEquals(R.string.error_photo_missing, photoError(null))
    }

    @Test
    fun oversizedPhotoIsRejected() {
        assertEquals(R.string.error_photo_too_large, photoError("A".repeat(MAX_PHOTO_CHARS + 1)))
    }

    @Test
    fun validPhotoIsAccepted() {
        assertNull(photoError("YWJj"))
    }
}
