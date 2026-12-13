package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_hasNamingStrategy_7_STest {

    // Interface without an explicit naming strategy (uses the default)
    @ConfigMapping(prefix = "no.strategy")
    interface NoStrategy {
    }

    // Interface with an explicit naming strategy
    @ConfigMapping(prefix = "with.strategy", namingStrategy = NamingStrategy.KEBAB_CASE)
    interface WithStrategy {
    }

    @Test
    public void testHasNamingStrategy() {
        // Instance representing an interface that does NOT declare a naming strategy
        ConfigMappingInterface noStrategyMapping = new ConfigMappingInterface(
                NoStrategy.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);

        assertFalse("hasNamingStrategy() should return false when no naming strategy is declared",
                noStrategyMapping.hasNamingStrategy());

        // Instance representing an interface that DOES declare a naming strategy
        ConfigMappingInterface withStrategyMapping = new ConfigMappingInterface(
                WithStrategy.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);

        assertTrue("hasNamingStrategy() should return true when a naming strategy is declared",
                withStrategyMapping.hasNamingStrategy());
    }
}
