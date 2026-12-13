package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link EnvConfigSource#getPropertyNames()} method.
 * The method simply delegates to the underlying {@code envVars#getNames()}.
 * This test replaces the private {@code envVars} field with a Mockito mock
 * and verifies that the delegation works correctly.
 */
public class EnvConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Prepare a deterministic set of property names
        Set<String> expectedNames = new HashSet<>();
        Collections.addAll(expectedNames, "HOME", "PATH", "JAVA_HOME");

        // Mock the internal ConfigSource (the type of envVars)
        // The actual type is ConfigSource, but we only need the getNames() method.
        io.smallrye.config.ConfigSource mockEnvVars = Mockito.mock(io.smallrye.config.ConfigSource.class);
        Mockito.when(mockEnvVars.getNames()).thenReturn(expectedNames);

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

        // Verify that the mock's getNames() method was indeed called
        Mockito.verify(mockEnvVars).getNames();
    }
}
