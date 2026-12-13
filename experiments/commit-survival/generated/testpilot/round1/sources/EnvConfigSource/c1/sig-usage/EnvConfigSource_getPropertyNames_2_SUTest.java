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

        // Assert: the returned set must be equal to the system environment key set
        assertNotNull("The returned set of property names must not be null", actualNames);
        assertEquals("The set of property names should match System.getenv() keys",
                expectedNames, actualNames);
    }
}
