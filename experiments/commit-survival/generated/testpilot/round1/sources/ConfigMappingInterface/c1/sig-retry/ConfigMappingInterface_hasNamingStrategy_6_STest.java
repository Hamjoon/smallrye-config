package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#hasNamingStrategy()}.
 */
public class ConfigMappingInterface_hasNamingStrategy_6_STest {

    @Test
    public void testHasNamingStrategy() {
        // Create a mock that calls real methods unless explicitly stubbed.
        // The default implementation of {@code hasNamingStrategy()} accesses
        // {@code getInterfaceType()}, so we also need to stub that method to avoid NPE.
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(mapping.getInterfaceType()).thenReturn(ConfigMappingInterface.class);

        // 1. When a naming strategy is present, hasNamingStrategy() must return true
        Mockito.when(mapping.getNamingStrategy())
                .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        assertTrue("hasNamingStrategy() should return true when a naming strategy is set",
                mapping.hasNamingStrategy());

        // 2. When no naming strategy is set (null), hasNamingStrategy() must return false
        Mockito.when(mapping.getNamingStrategy())
                .thenReturn(null);
        assertFalse("hasNamingStrategy() should return false when no naming strategy is set",
                mapping.hasNamingStrategy());
    }
}
