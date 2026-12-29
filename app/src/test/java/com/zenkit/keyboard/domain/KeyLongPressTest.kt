package com.zenkit.keyboard.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeyLongPressTest {
    @Test
    fun `top row letters map to digits`() {
        assertEquals("1", KeyLongPress.symbolFor('q'))
        assertEquals("0", KeyLongPress.symbolFor('p'))
        assertEquals("5", KeyLongPress.symbolFor('T'))
    }

    @Test
    fun `other letters map to symbols`() {
        assertEquals("@", KeyLongPress.symbolFor('a'))
        assertEquals("?", KeyLongPress.symbolFor('m'))
        assertEquals("\"", KeyLongPress.symbolFor('z'))
        assertTrue(('a'..'z').all { KeyLongPress.symbolFor(it) != null })
    }

    @Test
    fun `non letters have no mapping`() {
        assertNull(KeyLongPress.symbolFor(','))
        assertNull(KeyLongPress.symbolFor('1'))
    }
}
