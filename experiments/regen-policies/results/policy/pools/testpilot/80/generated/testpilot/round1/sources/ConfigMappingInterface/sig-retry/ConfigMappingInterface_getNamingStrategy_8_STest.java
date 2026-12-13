package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_8_STest {

    // Mapping with an explicit naming strategy
    @ConfigMapping(prefix = "explicit", namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE)
    interface ExplicitMapping {}

    // Mapping without an explicit naming strategy (should use the default)
    @ConfigMapping(prefix = "default")
    interface DefaultMapping {}

    @Test
    public void testGetNamingStrategy() {
        // Explicit naming strategy
        ConfigMapping.NamingStrategy explicitStrategy = ConfigMappingInterface.getNamingStrategy(ExplicitMapping.class);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, explicitStrategy);

        // Default naming strategy – SmallRye Config defaults to KEBAB_CASE
        ConfigMapping.NamingStrategy defaultStrategy = ConfigMappingInterface.getNamingStrategy(DefaultMapping.class);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, defaultStrategy);
    }
}
