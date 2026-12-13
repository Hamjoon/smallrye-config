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
        ConfigMappingInterface explicit = new ConfigMappingInterface(ExplicitMapping.class);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, explicit.getNamingStrategy());

        // Default naming strategy – SmallRye Config defaults to KEBAB_CASE
        ConfigMappingInterface defaults = new ConfigMappingInterface(DefaultMapping.class);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, defaults.getNamingStrategy());
    }
}
