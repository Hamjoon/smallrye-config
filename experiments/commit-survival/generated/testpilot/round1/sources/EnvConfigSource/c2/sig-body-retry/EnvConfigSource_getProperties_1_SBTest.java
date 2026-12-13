package io.smallrye.config;

import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.EnvName;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class EnvConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // -----------------------------------------------------------------
        // Mock the EnvVars dependency – this is the object that EnvConfigSource
        // uses internally to read the environment.
        // -----------------------------------------------------------------
        EnvConfigSource.EnvVars envVarsMock = Mockito.mock(EnvConfigSource.EnvVars.class);

        // -----------------------------------------------------------------
        // First entry – provides a map of multiple properties
        // -----------------------------------------------------------------
        EnvEntry entryWithMap = Mockito.mock(EnvEntry.class);
        Map<String, String> multiProps = new HashMap<>();
        multiProps.put("key1", "value1");
        multiProps.put("key2", "value2");
        Mockito.when(entryWithMap.getEntries()).thenReturn(multiProps);

        // -----------------------------------------------------------------
        // Second entry – provides a single name/value pair
        // -----------------------------------------------------------------
        EnvEntry entrySingle = Mockito.mock(EnvEntry.class);
        Mockito.when(entrySingle.getEntries()).thenReturn(null);
        Mockito.when(entrySingle.getName()).thenReturn("singleKey");
        Mockito.when(entrySingle.getValue()).thenReturn("singleValue");

        // -----------------------------------------------------------------
        // Build the environment map that the mocked EnvVars will return
        // -----------------------------------------------------------------
        Map<EnvName, EnvEntry> envMap = new HashMap<>();
        EnvName name1 = Mockito.mock(EnvName.class);
        EnvName name2 = Mockito.mock(EnvName.class);
        envMap.put(name1, entryWithMap);
        envMap.put(name2, entrySingle);

        Mockito.when(envVarsMock.getEnv()).thenReturn(envMap);

        // -----------------------------------------------------------------
        // Create a real EnvConfigSource instance using the public no‑arg ctor
        // and inject the mocked EnvVars via reflection (the field is private
        // and final in the production code).
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource();

        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, envVarsMock);

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        Map<String, String> result = source.getProperties();

        // -----------------------------------------------------------------
        // Verify the result contains all expected entries
        // -----------------------------------------------------------------
        assertNotNull(result);
        assertThat(result, aMapWithSize(3));
        assertThat(result, hasEntry("key1", "value1"));
        assertThat(result, hasEntry("key2", "value2"));
        assertThat(result, hasEntry("singleKey", "singleValue"));
    }
}
