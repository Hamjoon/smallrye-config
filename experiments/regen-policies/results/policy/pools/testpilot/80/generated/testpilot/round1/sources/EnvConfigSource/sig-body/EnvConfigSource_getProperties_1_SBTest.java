package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link EnvConfigSource#getProperties()} method.
 * The test creates a mock {@code envVars} object that returns a map containing
 * two different kinds of {@code EnvEntry} objects:
 * <ul>
 *   <li>An entry that supplies a non‑null {@code getEntries()} map.</li>
 *   <li>An entry that supplies {@code null} for {@code getEntries()}, forcing the
 *       method to fall back to {@code getName()} / {@code getValue()}.</li>
 * </ul>
 * The resulting properties map is then verified to contain the expected key/value pairs.
 */
public class EnvConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // ----- 1. Prepare mock EnvEntry objects ---------------------------------
        // Entry that provides a map of properties
        EnvConfigSource.EnvEntry entryWithMap = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Map<String, String> innerMap = Collections.singletonMap("inner.key", "inner.value");
        Mockito.when(entryWithMap.getEntries()).thenReturn(innerMap);
        // name/value are irrelevant when entries are present
        Mockito.when(entryWithMap.getName()).thenReturn("unused");
        Mockito.when(entryWithMap.getValue()).thenReturn("unused");

        // Entry that provides a single name/value pair
        EnvConfigSource.EnvEntry entrySimple = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Mockito.when(entrySimple.getEntries()).thenReturn(null);
        Mockito.when(entrySimple.getName()).thenReturn("simple.key");
        Mockito.when(entrySimple.getValue()).thenReturn("simple.value");

        // ----- 2. Prepare mock EnvName keys --------------------------------------
        EnvConfigSource.EnvName name1 = Mockito.mock(EnvConfigSource.EnvName.class);
        EnvConfigSource.EnvName name2 = Mockito.mock(EnvConfigSource.EnvName.class);

        // ----- 3. Assemble the map returned by envVars.getEnv() -----------------
        Map<EnvConfigSource.EnvName, EnvConfigSource.EnvEntry> envMap = new HashMap<>();
        envMap.put(name1, entryWithMap);
        envMap.put(name2, entrySimple);

        // ----- 4. Mock the EnvVars holder ----------------------------------------
        EnvConfigSource.EnvVars mockEnvVars = Mockito.mock(EnvConfigSource.EnvVars.class);
        Mockito.when(mockEnvVars.getEnv()).thenReturn(envMap);

        // ----- 5. Create a real EnvConfigSource and inject the mock ---------------
        EnvConfigSource source = new EnvConfigSource(); // uses default ctor
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, mockEnvVars);

        // ----- 6. Invoke the method under test ------------------------------------
        Map<String, String> properties = source.getProperties();

        // ----- 7. Verify the result -----------------------------------------------
        // Expected map contains both the inner map entry and the simple entry
        Map<String, String> expected = new HashMap<>();
        expected.putAll(innerMap);
        expected.put("simple.key", "simple.value");

        assertEquals("The properties map should contain exactly the expected entries",
                expected, properties);

        // Additional Hamcrest check (optional but demonstrates usage)
        assertThat(properties.entrySet(), Matchers.hasSize(2));
        assertThat(properties, Matchers.hasEntry("inner.key", "inner.value"));
        assertThat(properties, Matchers.hasEntry("simple.key", "simple.value"));
    }
}
