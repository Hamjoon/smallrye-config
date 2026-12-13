package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Optional;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_SBTest {

    @Test
    public void testGetOrdinal() {
        // ---- Scenario 1: factory provides a priority ----
        ConfigSourceFactory factoryWithPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithPriority.getPriority()).thenReturn(Optional.of(250));

        // Create a ConfigurableConfigSource that delegates to the mocked factory.
        ConfigurableConfigSource sourceWithPriority = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);
        // The real implementation uses a private field, but it also calls the protected getFactory() method.
        // Stub that method to return our mock factory.
        Mockito.when(sourceWithPriority.getFactory()).thenReturn(factoryWithPriority);

        int ordinalWithPriority = sourceWithPriority.getOrdinal();
        assertEquals("Ordinal should be the priority supplied by the factory", 250, ordinalWithPriority);

        // ---- Scenario 2: factory does NOT provide a priority (uses default) ----
        ConfigSourceFactory factoryWithoutPriority = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factoryWithoutPriority.getPriority()).thenReturn(Optional.empty());

        ConfigurableConfigSource sourceWithoutPriority = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(sourceWithoutPriority.getFactory()).thenReturn(factoryWithoutPriority);

        int ordinalWithoutPriority = sourceWithoutPriority.getOrdinal();
        // The default ordinal is defined in ConfigurableConfigSource as DEFAULT_ORDINAL (100 in the current implementation)
        int expectedDefault = 100; // adjust if the library changes the default
        assertEquals("Ordinal should fall back to the default when the factory provides no priority", expectedDefault, ordinalWithoutPriority);
    }
}
