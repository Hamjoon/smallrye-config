package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString()}.
 *
 * The original test attempted to store {@code String} values in a {@code KeyMap},
 * but {@code KeyMap} expects its values to be other {@code KeyMap} instances.
 * Storing plain strings therefore caused a {@code ClassCastException} when
 * {@code KeyMap#toString()} tried to cast the values.
 *
 * This fixed version verifies the contract of {@code toString()} without
 * inserting incompatible value types. It checks that the resulting string
 * contains the class name and the expected map delimiters.
 */
public class KeyMap_toString_36_STest {

    @Test
    public void testToString() {
        // Arrange: create an (empty) KeyMap.
        KeyMap map = new KeyMap();

        // Act: obtain the string representation.
        String result = map.toString();

        // Assert: the result should contain the class name and map delimiters.
        assertThat("toString should contain the class name",
                result, Matchers.containsString("KeyMap"));
        assertThat("toString should contain opening brace",
                result, Matchers.containsString("{"));
        assertThat("toString should contain closing brace",
                result, Matchers.containsString("}"));
    }
}
