package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link EnvConfigSource#getProperties()} method.
 */
public class EnvConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the inner types used by EnvConfigSource
        EnvConfigSource.EnvVars envVarsMock = Mockito.mock(EnvConfigSource.EnvVars.class);
        EnvConfigSource.EnvEntry entryWithMap = Mockito.mock(EnvConfigSource.EnvEntry.class);
        EnvConfigSource.EnvEntry entryWithoutMap = Mockito.mock(EnvConfigSource.EnvEntry.class);
        EnvConfigSource.EnvName nameWithMap = Mockito.mock(EnvConfigSource.EnvName.class);
        EnvConfigSource.EnvName nameWithoutMap = Mockito.mock(EnvConfigSource.EnvName.class);

        // Prepare a map that will be returned by entryWithMap.getEntries()
        Map<String, String> nestedMap = new HashMap<>();
        nestedMap.put("nested.key1", "nestedValue1");
        nestedMap.put("nested.key2", "nestedValue2");
        Mockito.when(entryWithMap.getEntries()).thenReturn(nestedMap);
        // entryWithMap's name/value are not used when entries != null, but we set them anyway
        Mockito.when(entryWithMap.getName()).thenReturn("unused");
        Mockito.when(entryWithMap.getValue()).thenReturn("unused");

        // entryWithoutMap returns null for getEntries() and provides a simple key/value
        Mockito.when(entryWithoutMap.getEntries()).thenReturn(null);
        Mockito.when(entryWithoutMap.getName()).thenReturn("simple.key");
        Mockito.when(entryWithoutMap.getValue()).thenReturn("simpleValue");

        // Build the environment map that EnvVars#getEnv() will return
        Map<EnvConfigSource.EnvName, EnvConfigSource.EnvEntry> envMap = new HashMap<>();
        envMap.put(nameWithMap, entryWithMap);
        envMap.put(nameWithoutMap, entryWithoutMap);
        Mockito.when(envVarsMock.getEnv()).thenReturn(envMap);

        // Create a real EnvConfigSource instance and inject the mocked EnvVars
        EnvConfigSource source = new EnvConfigSource();
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, envVarsMock);

        // ----- Act -----------------------------------------------------------
        Map<String, String> result = source.getProperties();

        // ----- Assert --------------------------------------------------------
        // Expected map contains all entries from the nested map plus the simple entry
        Map<String, String> expected = new HashMap<>(nestedMap);
        expected.put("simple.key", "simpleValue");

        assertEquals("Result map size should match expected size", expected.size(), result.size());
        assertThat("Result map should contain all expected entries", result.entrySet(),
                Matchers.containsInAnyOrder(expected.entrySet().toArray()));
    }
}
