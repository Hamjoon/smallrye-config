package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_4_STest {

    @Test
    public void testEquals() {
        // Exact match, whole strings
        assertTrue(PropertyName.equals("hello", 0, 5, "hello", 0, 5));

        // Match on substrings with different offsets
        // "bcd" from "abcde" (offset 1, len 3) vs "bcd" from "xxbcdyy" (offset 2, len 3)
        assertTrue(PropertyName.equals("abcde", 1, 3, "xxbcdyy", 2, 3));

        // Different lengths – should be false
        assertFalse(PropertyName.equals("hello", 0, 5, "hell", 0, 4));

        // Same length but different characters – PropertyName.equals is case‑insensitive,
        // so this should be true (the characters match ignoring case)
        assertTrue(PropertyName.equals("hello", 0, 5, "hELLo", 0, 5));

        // Empty strings – both empty substrings are equal
        assertTrue(PropertyName.equals("", 0, 0, "", 0, 0));

        // Empty substring vs non‑empty – should be false
        assertFalse(PropertyName.equals("nonempty", 0, 0, "nonempty", 0, 1));

        // Offsets that point to the end of the string with zero length – should be true
        assertTrue(PropertyName.equals("abc", 3, 0, "xyz", 3, 0));
    }
}
