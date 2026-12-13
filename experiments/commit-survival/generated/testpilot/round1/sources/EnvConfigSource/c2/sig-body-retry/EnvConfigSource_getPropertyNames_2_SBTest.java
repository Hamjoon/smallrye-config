package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;

public class EnvConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Mock the underlying ConfigSource that EnvConfigSource delegates to
        ConfigSource mockEnv = Mockito.mock(ConfigSource.class);
        Map<String, String> mockProperties = new HashMap<>();
        mockProperties.put("FOO", "fooValue");
        mockProperties.put("BAR", "barValue");
        Set<String> expectedNames = new HashSet<>(Arrays.asList("FOO", "BAR"));
        Mockito.when(mockEnv.getProperties()).thenReturn(mockProperties);

        // Create an instance of EnvConfigSource
        EnvConfigSource source = new EnvConfigSource();

        // Inject the mock into the private 'envVars' field via reflection
        java.lang.reflect.Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, mockEnv);

        // Invoke the method under test
        Set<String> actualNames = source.getPropertyNames();

        // Verify that the returned set matches the mocked set
        assertEquals(expectedNames, actualNames);
    }
}
