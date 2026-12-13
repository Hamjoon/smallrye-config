package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Create the source under test
        EnvConfigSource source = new EnvConfigSource();

        // Prepare a mock for the internal EnvVars holder
        @SuppressWarnings("unchecked")
        EnvConfigSource.EnvVars mockEnvVars = Mockito.mock(EnvConfigSource.EnvVars.class);

        // Define the names we expect to be returned
        Set<String> expectedNames = new HashSet<>();
        expectedNames.add("FOO");
        expectedNames.add("BAR");
        Mockito.when(mockEnvVars.getNames()).thenReturn(expectedNames);

        // Inject the mock into the private field 'envVars' of EnvConfigSource
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, mockEnvVars);

        // Invoke the method under test
        Set<String> actualNames = source.getPropertyNames();

        // Verify that the returned set matches the stubbed set
        assertThat(actualNames, Matchers.is(expectedNames));
        // Also verify that the mock was consulted exactly once
        Mockito.verify(mockEnvVars, Mockito.times(1)).getNames();
    }
}
