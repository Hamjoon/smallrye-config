package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#hasNamingStrategy()}.
 */
public class ConfigMappingInterface_hasNamingStrategy_6_STest {

    /**
     * Dummy configuration mapping interface used only to provide a non‑null
     * {@code interfaceType} for the mock. The actual annotation values are not
     * important for the {@code hasNamingStrategy()} logic.
     */
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    @Test
    public void testHasNamingStrategy() {
        // Create a mock that calls real methods unless they are stubbed.
        ConfigMappingInterface cmi = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Stub the required method so that the default implementation can work
        // without throwing a NullPointerException.
        Mockito.when(cmi.getInterfaceType()).thenReturn(DummyConfig.class);

        // Scenario 1: no naming strategy (null) → hasNamingStrategy() must return false.
        Mockito.when(cmi.getNamingStrategy()).thenReturn(null);
        assertFalse("hasNamingStrategy() should return false when naming strategy is null",
                cmi.hasNamingStrategy());

        // Scenario 2: a concrete naming strategy is present → hasNamingStrategy() must return true.
        Mockito.when(cmi.getNamingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);
        assertTrue("hasNamingStrategy() should return true when a naming strategy is set",
                cmi.hasNamingStrategy());
    }
}
