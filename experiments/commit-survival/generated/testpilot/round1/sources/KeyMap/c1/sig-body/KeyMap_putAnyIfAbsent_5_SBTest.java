package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAnyIfAbsent_5_SBTest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the primary KeyMap that will hold the "any" reference
        KeyMap<String> primary = new KeyMap<>();

        // First insertion: the map has no "any" yet, so the method should store it and return null
        KeyMap<String> firstAny = new KeyMap<>();
        KeyMap<String> resultFirst = primary.putAnyIfAbsent(firstAny);
        assertNull("When no previous 'any' exists, putAnyIfAbsent should return null", resultFirst);

        // Second insertion: the map already has an "any" (firstAny), so it must not replace it
        // and must return the existing instance
        KeyMap<String> secondAny = new KeyMap<>();
        KeyMap<String> resultSecond = primary.putAnyIfAbsent(secondAny);
        assertSame("When an 'any' is already present, putAnyIfAbsent should return the existing instance",
                firstAny, resultSecond);
    }
}
