package com.example.data.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {

    @Test
    fun `hash verifies the correct pin and rejects others`() {
        val stored = PinHasher.hash("8642")
        assertTrue(PinHasher.verify("8642", stored))
        assertFalse(PinHasher.verify("8643", stored))
        assertFalse(PinHasher.verify("", stored))
    }

    @Test
    fun `stored value does not contain the pin and is salted`() {
        val first = PinHasher.hash("8642")
        val second = PinHasher.hash("8642")
        assertFalse(first.contains("8642"))
        assertNotEquals(first, second)
        assertTrue(PinHasher.verify("8642", first))
        assertTrue(PinHasher.verify("8642", second))
    }

    @Test
    fun `malformed stored values never verify`() {
        assertFalse(PinHasher.verify("1234", null))
        assertFalse(PinHasher.verify("1234", ""))
        assertFalse(PinHasher.verify("1234", "1234"))
        assertFalse(PinHasher.verify("1234", "pbkdf2-sha256\$notanumber\$AA==\$AA=="))
        assertFalse(PinHasher.verify("1234", "pbkdf2-sha256\$120000\$!!!\$AA=="))
    }

    @Test
    fun `default pin is recognised`() {
        assertTrue(PinHasher.isDefaultPin("1234"))
        assertFalse(PinHasher.isDefaultPin("1235"))
    }
}
