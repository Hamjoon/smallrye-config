package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link EnvConfigSource#getPropertyNames()} method.
 * The method delegates to the underlying {@code envVars} source.
 * This test replaces the private {@code envVars} field with a Mockito mock
 * and verifies that the delegation works correctly.
 */
public class EnvConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Prepare a deterministic set of property names
        Set<String> expectedNames = new HashSet<>();
        Collections.addAll(expectedNames, "HOME", "PATH", "JAVA_HOME");

        // Create a map that the mock ConfigSource will return via getProperties()
        Map<String, String> envMap = new HashMap<>();
        for (String name : expectedNames) {
            envMap.put(name, "dummyValue");
        }

        // Mock the internal ConfigSource (the type of envVars)
        ConfigSource mockEnvVars = Mockito.mock(ConfigSource.class);
        Mockito.when(mockEnvVars.getProperties()).thenReturn(envMap);

        // Create the EnvConfigSource instance (uses the default constructor)
        EnvConfigSource envConfigSource = new EnvConfigSource();

        // Inject the mock into the private field 'envVars' via reflection
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(envConfigSource, mockEnvVars);

        // Invoke the method under test
        Set<String> actualNames = envConfigSource.getPropertyNames();

        // Verify delegation: the returned set must be exactly the one supplied by the mock
        assertThat(actualNames, Matchers.is(expectedNames));

        // Verify that the mock's getProperties() method was indeed called
        Mockito.verify(mockEnvVars).getProperties();
    }
}
