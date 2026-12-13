package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test that {@link DefaultValuesConfigSource#getValue(String)} correctly prefers an exact match
 * over a wildcard and returns {@code null} when no match is found.
 *
 * The {@code DefaultValuesConfigSource} class only provides a public constructor that accepts a
 * single {@code Map<String,String>} containing both exact and wildcard entries.  The original
 * test attempted to use a non‑existent two‑argument constructor, which caused a
 * {@code NoSuchMethodException}.  This fixed version uses the correct constructor and places
 * the wildcard entry directly into the same map.
 */
public class DefaultValuesConfigSource_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // Populate the defaults map with an exact property and a wildcard property.
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "direct");   // exact match
        defaults.put("my.*", "wild");        // wildcard match

        // Use the public constructor that accepts a single map.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Exact match should win over the wildcard.
        assertEquals("direct", source.getValue("my.prop"));

        // No exact match – the wildcard should be applied.
        assertEquals("wild", source.getValue("my.other"));

        // No match at all – should return null.
        assertNull(source.getValue("unknown"));
    }
}
