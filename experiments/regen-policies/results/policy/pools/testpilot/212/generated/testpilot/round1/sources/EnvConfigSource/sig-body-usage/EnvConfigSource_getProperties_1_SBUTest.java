package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link EnvConfigSource#getProperties()} implementation.
 *
 * The test builds a synthetic environment map containing:
 * <ul>
 *   <li>An {@code EnvEntry} that itself holds a map of entries (simulating a multi‑value env variable).</li>
 *   <li>An {@code EnvEntry} that represents a simple key/value pair.</li>
 * </ul>
 * The expected result is a flat {@code Map<String,String>} that merges both sources.
 */
public class EnvConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // ---- 1. Prepare mock EnvEntry that returns a map of entries ----
        @SuppressWarnings("unchecked")
        Map<String, String> innerMap = new HashMap<>();
        innerMap.put("innerKey", "innerValue");

        EnvEntry entryWithMap = Mockito.mock(EnvEntry.class);
        Mockito.when(entryWithMap.getEntries()).thenReturn(innerMap);
        // name/value are irrelevant when entries are present
        Mockito.when(entryWithMap.getName()).thenReturn("unused");
        Mockito.when(entryWithMap.getValue()).thenReturn("unused");

        // ---- 2. Prepare mock EnvEntry that returns a single key/value ----
        EnvEntry simpleEntry = Mockito.mock(EnvEntry.class);
        Mockito.when(simpleEntry.getEntries()).thenReturn(null);
        Mockito.when(simpleEntry.getName()).thenReturn("simpleKey");
        Mockito.when(simpleEntry.getValue()).thenReturn("simpleValue");

        // ---- 3. Build the synthetic environment map ----
        @SuppressWarnings("unchecked")
        Map<EnvName, EnvEntry> envMap = new HashMap<>();
        envMap.put(Mockito.mock(EnvName.class), entryWithMap);
        envMap.put(Mockito.mock(EnvName.class), simpleEntry);

        // ---- 4. Mock the EnvVars holder that EnvConfigSource uses internally ----
        EnvVars mockEnvVars = Mockito.mock(EnvVars.class);
        Mockito.when(mockEnvVars.getEnv()).thenReturn(envMap);

        // ---- 5. Instantiate EnvConfigSource and inject the mock via reflection ----
        EnvConfigSource source = new EnvConfigSource(); // uses the default constructor
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, mockEnvVars);

        // ---- 6. Invoke the method under test ----
        Map<String, String> result = source.getProperties();

        // ---- 7. Verify the merged map contains both the inner map entry and the simple entry ----
        assertNotNull("Resulting properties map must not be null", result);
        assertEquals("Result map should contain exactly two entries", 2, result.size());
        assertEquals("innerValue", result.get("innerKey"));
        assertEquals("simpleValue", result.get("simpleKey"));
    }
}
