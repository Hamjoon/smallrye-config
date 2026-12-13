package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvVars;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 */
public class EnvConfigSource_hasPropertyName_4_SBTest {

    @Test
    public void testHasPropertyName() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a mock EnvVars that returns a controlled map of environment variables.
        EnvVars mockEnvVars = Mockito.mock(EnvVars.class);

        // Prepare a map that contains a known property and omits another.
        Map<EnvName, String> envMap = new HashMap<>();
        envMap.put(new EnvName("existing.property"), "someValue"); // present
        // note: we deliberately do NOT put "missing.property"

        // Stub the mock to return the map.
        Mockito.when(mockEnvVars.getEnv()).thenReturn(envMap);

        // Create the EnvConfigSource instance under test.
        EnvConfigSource source = new EnvConfigSource();

        // Inject the mock EnvVars into the private field 'envVars' via reflection.
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, mockEnvVars);

        // ----- act & assert --------------------------------------------------
        // Property that exists should return true.
        assertThat("hasPropertyName should return true for an existing key",
                source.hasPropertyName("existing.property"), is(true));

        // Property that does not exist should return false.
        assertThat("hasPropertyName should return false for a missing key",
                source.hasPropertyName("missing.property"), is(false));
    }
}
