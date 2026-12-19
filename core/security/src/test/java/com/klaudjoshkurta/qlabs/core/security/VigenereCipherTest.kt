package com.klaudjoshkurta.qlabs.core.security

import org.junit.Assert.assertEquals
import org.junit.Test

class VigenereCipherTest {

    @Test
    fun matchesTheTextbookExample() {
        assertEquals("LXFOPVEFRNHR", VigenereCipher.encode("ATTACKATDAWN", "LEMON"))
    }

    @Test
    fun decodeReversesEncodeAndKeepsCaseAndPunctuation() {
        val message = "Meet at the Blue Bar, 21:00. Come alone!"
        val coded = VigenereCipher.encode(message, "Vesper Lynd")
        assertEquals(message, VigenereCipher.decode(coded, "vesperlynd"))
    }

    @Test
    fun aKeyWithoutLettersLeavesTextAlone() {
        assertEquals("Hello", VigenereCipher.encode("Hello", "007"))
    }
}
