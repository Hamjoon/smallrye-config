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
public class EnvConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the EnvConfigSource and inject a mocked envVars
        // -----------------------------------------------------------------
        EnvConfigSource configSource = new EnvConfigSource();

        // Mock the inner EnvVars holder
        EnvConfigSource.EnvVars mockEnvVars = Mockito.mock(EnvConfigSource.EnvVars.class);

        // Mock two distinct EnvName keys (the actual value is irrelevant)
        EnvConfigSource.EnvName nameWithMap = Mockito.mock(EnvConfigSource.EnvName.class);
        EnvConfigSource.EnvName nameSimple   = Mockito.mock(EnvConfigSource.EnvName.class);

        // -----------------------------------------------------------------
        // 1) An EnvEntry that provides a map of entries (getEntries() != null)
        // -----------------------------------------------------------------
        EnvConfigSource.EnvEntry entryWithMap = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Map<String, String> innerMap = new HashMap<>();
        innerMap.put("key1", "value1");
        Mockito.when(entryWithMap.getEntries()).thenReturn(innerMap);
        // name/value are not consulted when entries are present, but stub them anyway
        Mockito.when(entryWithMap.getName()).thenReturn("unused");
        Mockito.when(entryWithMap.getValue()).thenReturn("unused");

        // -----------------------------------------------------------------
        // 2) An EnvEntry that provides a single name/value pair (getEntries() == null)
        // -----------------------------------------------------------------
        EnvConfigSource.EnvEntry entrySimple = Mockito.mock(EnvConfigSource.EnvEntry.class);
        Mockito.when(entrySimple.getEntries()).thenReturn(null);
        Mockito.when(entrySimple.getName()).thenReturn("key2");
        Mockito.when(entrySimple.getValue()).thenReturn("value2");

        // Assemble the map returned by envVars.getEnv()
        Map<EnvConfigSource.EnvName, EnvConfigSource.EnvEntry> envMap = new HashMap<>();
        envMap.put(nameWithMap, entryWithMap);
        envMap.put(nameSimple, entrySimple);
        Mockito.when(mockEnvVars.getEnv()).thenReturn(envMap);

        // Inject the mock into the EnvConfigSource instance via reflection
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(configSource, mockEnvVars);

        // -----------------------------------------------------------------
        // Act – call the method under test
        // -----------------------------------------------------------------
        Map<String, String> properties = configSource.getProperties();

        // -----------------------------------------------------------------
        // Assert – verify that both kinds of entries are present
        // -----------------------------------------------------------------
        assertThat(properties, Matchers.hasEntry("key1", "value1"));
        assertThat(properties, Matchers.hasEntry("key2", "value2"));
        assertEquals("Exactly two properties should be returned", 2, properties.size());
    }
}
