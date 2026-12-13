package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Set;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getPropertyNames()}.
 * The default method should return a new, empty {@link java.util.HashSet} on each call.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Create a mock that calls real default methods
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // First invocation – should be a non‑null, empty set
        Set<String> first = source.getPropertyNames();
        assertNotNull("The returned set must not be null", first);
        assertTrue("The returned set must be empty initially", first.isEmpty());

        // Second invocation – must be a different instance (defensive copy)
        Set<String> second = source.getPropertyNames();
        assertNotNull("The second call must also return a non‑null set", second);
        assertTrue("The second set must also be empty", second.isEmpty());
        assertNotSame("Each call should return a new Set instance", first, second);

        // Mutate the first set and verify it does not affect subsequent calls
        first.add("someKey");
        assertTrue("The mutated first set should contain the added key", first.contains("someKey"));
        Set<String> third = source.getPropertyNames();
        assertFalse("A new call must not see modifications made to a previous set", third.contains("someKey"));
        assertTrue("The new set must still be empty", third.isEmpty());
    }
}
