package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class NameIterator_getName_Test {

    /**
     * Data provider for {@link #getName_parameterized(String, String)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideNamesForGetName() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("config.property", "config.property"), org.junit.jupiter.params.provider.Arguments.of("", ""));
    }

    @Test
    void getName_simple() {
        String input = "foo.bar";
        NameIterator iterator = new NameIterator(input);
        assertEquals(input, iterator.getName(), "getName() should return the exact string supplied to the constructor");
    }

    @Test
    void getName_emptyString() {
        String input = "";
        NameIterator iterator = new NameIterator(input);
        assertEquals(input, iterator.getName(), "getName() must correctly handle an empty name");
    }

    @Test
    void getName_startAtEndFlag() {
        String input = "one.two.three";
        // startAtEnd = true positions the iterator at the end, but the name remains unchanged
        NameIterator iterator = new NameIterator(input, true);
        assertEquals(input, iterator.getName(), "getName() should be independent of the startAtEnd flag");
    }

    @Test
    void constructor_nullName_throws() {
        assertThrows(IllegalArgumentException.class, () -> new NameIterator(null), "Constructor must reject a null name");
    }

    @Test
    void constructor_nameTooLong_throws() {
        // Build a string longer than NameIterator.MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Constructor must reject a name longer than MAX_LENGTH");
        assertTrue(ex.getMessage().contains("Name is too long"), "Exception message should indicate that the name is too long");
    }

    @Test
    void constructor_invalidPos_throws() {
        // Position must be -1, name.length() or point to a '.' delimiter.
        // Here we pass a position that is not a delimiter.
        assertThrows(IllegalArgumentException.class, () -> new NameIterator("foo.bar", 1), "Constructor must reject a position that is not on a delimiter");
    }

    /**
     * Verify that a name of exactly {@link NameIterator#MAX_LENGTH} characters
     * is handled without truncation or errors.
     */
    @Test
    void getName_maxLengthAllowed() {
        // Build a string consisting of 'a' repeated MAX_LENGTH times
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        String maxLengthName = sb.toString();
        NameIterator iterator = new NameIterator(maxLengthName);
        assertEquals(NameIterator.MAX_LENGTH, iterator.getName().length(), "The length of the returned name must equal MAX_LENGTH");
        assertEquals(maxLengthName, iterator.getName(), "getName() should return the full max‑length string unchanged");
    }

    /**
     * Parameterized test that groups the two normal scenarios (non‑empty and empty)
     * using a data provider. This demonstrates the use of @ParameterizedTest
     * while keeping the explicit tests above for readability.
     */
    @ParameterizedTest(name = "{index}: input=''{0}'' → expected=''{1}''")
    @MethodSource("provideNamesForGetName")
    void getName_parameterized(String input, String expected) {
        NameIterator iterator = new NameIterator(input);
        assertEquals(expected, iterator.getName(), "getName() should return the supplied name unchanged");
    }
}
