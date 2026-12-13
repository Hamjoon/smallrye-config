package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link KeyMap#toString()} implementation.
 */
public class KeyMap_toString_36_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a KeyMap and populate it with a few entries
        // The KeyMap class provides a static factory method {@code of()} that returns a mutable instance.
        // Using the factory method avoids the ClassCastException that occurs when trying to instantiate
        // the class directly.
        KeyMap map = KeyMap.of();
        map.put("alpha", "A");
        map.put("beta", "B");
        map.put("numeric", 42); // the map stores Object values, so an Integer is acceptable

        // Act: obtain the string representation
        String result = map.toString();

        // Assert: the result is non‑null and contains the expected key/value pairs
        assertNotNull("toString() must not return null", result);
        // The exact format is not part of the contract, but the representation should contain the keys and values
        assertThat(result, Matchers.containsString("alpha"));
        assertThat(result, Matchers.containsString("A"));
        assertThat(result, Matchers.containsString("beta"));
        assertThat(result, Matchers.containsString("B"));
        assertThat(result, Matchers.containsString("numeric"));
        assertThat(result, Matchers.containsString("42"));
    }
}
