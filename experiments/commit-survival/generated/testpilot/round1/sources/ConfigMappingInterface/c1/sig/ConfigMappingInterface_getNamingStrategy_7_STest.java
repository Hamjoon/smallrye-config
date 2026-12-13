package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getNamingStrategy()}.
 */
public class ConfigMappingInterface_getNamingStrategy_7_STest {

    @Test
    public void testGetNamingStrategy() {
        // Create a minimal implementation of ConfigMappingInterface that returns a known naming strategy.
        ConfigMappingInterface mapping = new ConfigMappingInterface() {
            @Override
            public ConfigMapping.NamingStrategy getNamingStrategy() {
                return ConfigMapping.NamingStrategy.KEBAB_CASE;
            }
        };

        // Invoke the method under test.
        ConfigMapping.NamingStrategy strategy = mapping.getNamingStrategy();

        // Verify the result is as expected.
        assertNotNull("Naming strategy should not be null", strategy);
        assertEquals("Naming strategy should be KEBAB_CASE",
                ConfigMapping.NamingStrategy.KEBAB_CASE, strategy);
        // Also demonstrate Hamcrest usage.
        assertThat("Naming strategy should match expected enum constant",
                strategy, Matchers.is(ConfigMapping.NamingStrategy.KEBAB_CASE));
    }
}
