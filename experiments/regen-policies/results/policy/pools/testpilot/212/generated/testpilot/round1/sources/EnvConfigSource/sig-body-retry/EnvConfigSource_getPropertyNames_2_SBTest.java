package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests for {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a mock EnvVars that returns a known set of names
        EnvConfigSource.EnvVars mockEnvVars = Mockito.mock(EnvConfigSource.EnvVars.class);
        Set<String> expectedNames = new HashSet<>(Arrays.asList("FOO", "BAR", "BAZ"));
        Mockito.when(mockEnvVars.getNames()).thenReturn(expectedNames);

        // EnvConfigSource has a package‑private constructor that accepts the EnvVars instance
        // and an ordinal. Because this test resides in the same package, we can invoke it directly.
        // The ordinal value is not relevant for this test, so we use 0.
        EnvConfigSource configSource = new EnvConfigSource(mockEnvVars, 0);

        // Act: retrieve the property names from the source
        Set<String> actualNames = configSource.getPropertyNames();

        // Assert: the returned set should contain exactly the names supplied by the mock
        assertEquals("The set returned by getPropertyNames should contain the expected names",
                expectedNames, actualNames);
    }
}
