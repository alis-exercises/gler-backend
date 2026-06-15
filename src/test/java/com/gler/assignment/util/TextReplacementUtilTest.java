package com.gler.assignment.util;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextReplacementUtilTest {

    @Test
    void replaceFirstAndLastCharacters_replacesForValidLength() {
        String result = TextReplacementUtil.replaceFirstAndLastCharacters("elephant");
        assertEquals("*lephan$", result);
    }

    @Test
    void replaceFirstAndLastCharacters_returnsInputWhenLengthLessThanTwo() {
        assertEquals("", TextReplacementUtil.replaceFirstAndLastCharacters(""));
        assertEquals("a", TextReplacementUtil.replaceFirstAndLastCharacters("a"));
    }

    @Test
    void privateConstructor_isAccessibleViaReflection() throws Exception {
        Constructor<TextReplacementUtil> constructor = TextReplacementUtil.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        Object instance = constructor.newInstance();
        assertNotNull(instance);
    }
}
