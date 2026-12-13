package io.smallrye.config;

import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real EnvConfigSource instance (uses the default ctor)
        // -----------------------------------------------------------------
        EnvConfigSource configSource = new EnvConfigSource();

        // -----------------------------------------------------------------
        // 2. Mock the internal "envVars" dependency.
        // -----------------------------------------------------------------
        EnvVars envVarsMock = Mockito.mock(EnvVars.class);

        // -----------------------------------------------------------------
        // 3. Prepare a map that will be returned by envVars.getEnv()
        // -----------------------------------------------------------------
        //   a) Simple entry – getEntries() returns null, so the key/value
        //      pair is taken from getName()/getValue().
        //   b) Complex entry – getEntries() returns a map that should be
        //      merged into the result.
        // -----------------------------------------------------------------
        EnvName envNameSimple = Mockito.mock(EnvName.class);
        EnvName envNameComplex = Mockito.mock(EnvName.class);

        // mock the simple EnvEntry
        EnvEntry simpleEntry = Mockito.mock(EnvEntry.class);
        Mockito.when(simpleEntry.getEntries()).thenReturn(null);
        Mockito.when(simpleEntry.getName()).thenReturn("SIMPLE_KEY");
        Mockito.when(simpleEntry.getValue()).thenReturn("simpleValue");

        // mock the complex EnvEntry
        EnvEntry complexEntry = Mockito.mock(EnvEntry.class);
        Map<String, String> nestedMap = new HashMap<>();
        nestedMap.put("nested.key1", "value1");
        nestedMap.put("nested.key2", "value2");
        Mockito.when(complexEntry.getEntries()).thenReturn(nestedMap);
        // name/value are irrelevant when entries are present, but we set them anyway
        Mockito.when(complexEntry.getName()).thenReturn("COMPLEX_KEY");
        Mockito.when(complexEntry.getValue()).thenReturn("shouldBeIgnored");

        // build the env map
        Map<Object, Object> envMap = new HashMap<>();
        envMap.put(envNameSimple, simpleEntry);
        envMap.put(envNameComplex, complexEntry);

        // stub envVars.getEnv() to return the map above
        Mockito.when(envVarsMock.getEnv()).thenReturn(envMap);

        // -----------------------------------------------------------------
        // 4. Inject the mock into the EnvConfigSource instance via reflection.
        // -----------------------------------------------------------------
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(configSource, envVarsMock);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        Map<String, String> result = configSource.getProperties();

        // -----------------------------------------------------------------
        // 6. Verify the result contains both the simple key/value and the
        //    nested entries from the complex entry.
        // -----------------------------------------------------------------
        assertNotNull(result);
        // simple entry
        assertThat(result, hasEntry("SIMPLE_KEY", "simpleValue"));
        // nested entries
        assertThat(result, hasEntry("nested.key1", "value1"));
        assertThat(result, hasEntry("nested.key2", "value2"));
        // the complex entry's own name/value must NOT appear (because entries != null)
        assertThat(result.keySet(), not(hasItem("COMPLEX_KEY")));
    }
}
