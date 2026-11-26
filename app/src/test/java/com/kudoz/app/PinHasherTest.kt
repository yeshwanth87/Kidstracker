package com.kudoz.app

import com.kudoz.app.data.local.PinHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {

    @Test
    fun hashesAndVerifiesParentPinCorrectly() {
        val salt = PinHasher.generateSaltHex()
        val hash = PinHasher.hashPin("2468", salt)

        assertTrue(PinHasher.verify("2468", salt, hash))
        assertFalse(PinHasher.verify("1234", salt, hash))
        assertFalse(PinHasher.verify("", salt, hash))
    }

    @Test
    fun generatesUniqueSaltsAndDistinctHashes() {
        val salt1 = PinHasher.generateSaltHex()
        val salt2 = PinHasher.generateSaltHex()

        assertNotEquals(salt1, salt2)
        assertNotEquals(
            PinHasher.hashPin("1357", salt1),
            PinHasher.hashPin("1357", salt2)
        )
    }
}
