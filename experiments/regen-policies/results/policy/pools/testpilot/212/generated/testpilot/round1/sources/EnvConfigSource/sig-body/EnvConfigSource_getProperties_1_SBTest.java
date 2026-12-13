package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock the internal EnvVars hierarchy used by EnvConfigSource
        // -----------------------------------------------------------------
        // Mock the container that supplies the environment map
        EnvConfigSource.EnvVars envVars = Mockito.mock(EnvConfigSource.EnvVars.class);

        // Mock two distinct keys (EnvName) – the concrete type is irrelevant
        EnvConfigSource.EnvName keySimple = Mockito.mock(EnvConfigSource.EnvName.class);
        EnvConfigSource.EnvName keyNested = Mockito.mock(EnvConfigSource.EnvName.class);

        // Mock the corresponding entries
        EnvConfigSource.EnvEntry entrySimple = Mockito.mock(EnvConfigSource.EnvEntry.class);
        EnvConfigSource.EnvEntry entryNested = Mockito.mock(EnvConfigSource.EnvEntry.class);

        // Build the map that envVars.getEnv() will return
        Map<EnvConfigSource.EnvName, EnvConfigSource.EnvEntry> envMap = new HashMap<>();
        envMap.put(keySimple, entrySimple);
        envMap.put(keyNested, entryNested);
        Mockito.when(envVars.getEnv()).thenReturn(envMap);

        // ----- entrySimple: a plain variable (no nested map) -----------------
        Mockito.when(entrySimple.getEntries()).thenReturn(null);               // triggers the else‑branch
        Mockito.when(entrySimple.getName()).thenReturn("SOME_VAR");
        Mockito.when(entrySimple.getValue()).thenReturn("value1");

        // ----- entryNested: an entry that already contains a map ---------------
        Map<String, String> nestedMap = new HashMap<>();
        nestedMap.put("nested.key", "nestedValue");
        Mockito.when(entryNested.getEntries()).thenReturn(nestedMap);          // triggers the if‑branch

        // -----------------------------------------------------------------
        // Act – create a real EnvConfigSource and inject the mock via reflection
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource(); // default constructor
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, envVars);

        // Call the method under test
        Map<String, String> properties = source.getProperties();

        // -----------------------------------------------------------------
        // Assert – the resulting map must contain both the simple and nested entries
        // -----------------------------------------------------------------
        assertThat(properties, Matchers.aMapWithSize(2));
        assertThat(properties, Matchers.hasEntry("SOME_VAR", "value1"));
        assertThat(properties, Matchers.hasEntry("nested.key", "nestedValue"));
    }
}
