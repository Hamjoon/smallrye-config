package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvVars;
import io.smallrye.config.EnvName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 */
public class EnvConfigSource_hasPropertyName_4_SBTest {

    @Test
    public void testHasPropertyName() throws Exception {
        // Prepare a fake environment map
        Map<EnvName, String> fakeEnv = new HashMap<>();
        fakeEnv.put(new EnvName("my.prop"), "someValue"); // property that should be found
        // The map does NOT contain "missing.prop"

        // Mock EnvVars to return the fake map
        EnvVars mockEnvVars = Mockito.mock(EnvVars.class);
        Mockito.when(mockEnvVars.getEnv()).thenReturn(fakeEnv);

        // Create the EnvConfigSource instance (using the default constructor)
        EnvConfigSource source = new EnvConfigSource();

        // Inject the mock EnvVars into the private field of EnvConfigSource
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, mockEnvVars);

        // Positive case – the property exists (after EnvName conversion)
        assertTrue("hasPropertyName should return true for an existing env variable",
                source.hasPropertyName("my.prop"));

        // Negative case – the property does not exist
        assertFalse("hasPropertyName should return false for a missing env variable",
                source.hasPropertyName("missing.prop"));
    }
}
