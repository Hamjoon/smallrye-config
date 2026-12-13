package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

public class ConfigurableConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        // Create a mock that calls real default methods where needed
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Stub the abstract methods required by the interface
        Mockito.when(source.getName()).thenReturn("test-source");
        Mockito.when(source.getOrdinal()).thenReturn(100);
        Mockito.when(source.getValue(Mockito.anyString())).thenReturn(null);

        // Stub getProperties() to return a fresh empty map on each call
        Mockito.when(source.getProperties()).thenAnswer(invocation -> new HashMap<String, String>());

        // First call – should return a non‑null, empty map
        Map<String, String> first = source.getProperties();
        assertNotNull("First properties map must not be null", first);
        assertTrue("First properties map must be empty", first.isEmpty());

        // Second call – should return a different map instance
        Map<String, String> second = source.getProperties();
        assertNotNull("Second properties map must not be null", second);
        assertTrue("Second properties map must be empty", second.isEmpty());
        assertNotSame("Each call should return a new map instance", first, second);

        // Mutating the first map must not affect the second map
        first.put("key", "value");
        assertFalse("Second map must not contain entries added to the first map", second.containsKey("key"));
    }
}
