package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link EnvConfigSource#getPropertyNames()} implementation.
 *
 * The {@code EnvConfigSource} normalises environment variable names:
 *   - Upper‑case letters become lower‑case.
 *   - Underscores are converted to dots.
 *
 * This test supplies a synthetic environment map and verifies that the
 * returned property name set contains the correctly normalised keys.
 */
public class EnvConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // ----- arrange -------------------------------------------------------
        // Create a fake environment map with a variety of key styles.
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "1234");          // upper‑case with underscore
        fakeEnv.put("another_prop", "abcd");     // lower‑case with underscore
        fakeEnv.put("MIXED_Case_Var", "xyz");    // mixed case with underscores

        // Construct the EnvConfigSource using the fake map.
        // EnvConfigSource provides a constructor for testing purposes.
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // ----- act -----------------------------------------------------------
        Set<String> propertyNames = source.getPropertyNames();

        // ----- assert --------------------------------------------------------
        // Expected normalised property names.
        Set<String> expected = new HashSet<>();
        expected.add("my.prop");
        expected.add("another.prop");
        expected.add("mixed.case.var");

        // The size must match the number of entries we supplied.
        assertEquals("The number of property names returned is incorrect",
                     expected.size(), propertyNames.size());

        // All expected names must be present.
        assertTrue("Returned property names do not contain the expected set",
                   propertyNames.containsAll(expected));
    }
}
