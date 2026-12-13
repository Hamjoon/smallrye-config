package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Create a mock that calls real default methods.
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // The default implementation should return a non‑null, empty Set.
        Set<String> firstCall = source.getPropertyNames();
        assertNotNull("The returned Set must not be null", firstCall);
        assertTrue("The returned Set must be empty initially", firstCall.isEmpty());

        // The Set returned should be a fresh instance each time (modifying one must not affect another).
        firstCall.add("dummy");
        Set<String> secondCall = source.getPropertyNames();
        assertTrue("A new call must return an empty Set again", secondCall.isEmpty());
        assertFalse("The first Set should contain the added element", firstCall.isEmpty());
        assertEquals("The first Set should contain exactly the element we added", 1, firstCall.size());
        assertTrue("The first Set should contain the element we added", firstCall.contains("dummy"));
    }
}
