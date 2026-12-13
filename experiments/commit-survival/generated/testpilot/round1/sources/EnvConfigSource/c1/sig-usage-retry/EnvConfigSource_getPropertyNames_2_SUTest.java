package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class EnvConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: obtain the current process environment
        Map<String, String> systemEnv = System.getenv();
        Set<String> expectedNames = systemEnv.keySet();

        // Act: create the EnvConfigSource and retrieve its property names
        EnvConfigSource envConfigSource = new EnvConfigSource();
        Set<String> actualNames = envConfigSource.getPropertyNames();

        // Assert: the returned set must not be null and must contain at least the original env keys
        assertNotNull("The returned set of property names must not be null", actualNames);
        assertTrue("The set of property names should contain all System.getenv() keys",
                actualNames.containsAll(expectedNames));
    }
}
