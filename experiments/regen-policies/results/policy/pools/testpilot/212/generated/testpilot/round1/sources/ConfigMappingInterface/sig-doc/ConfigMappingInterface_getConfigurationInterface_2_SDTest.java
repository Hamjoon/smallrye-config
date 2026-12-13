package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getConfigurationInterface_2_SDTest {

    // A valid configuration mapping interface
    @ConfigMapping(prefix = "my.prefix", namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE)
    interface ValidConfig {
        // no methods needed for this test
    }

    // An interface that is NOT a configuration mapping
    interface NotAConfig {
    }

    @Test
    public void testGetConfigurationInterface() {
        // ----- Positive case: a proper @ConfigMapping interface -----
        ConfigMappingInterface cfgInfo = ConfigMappingInterface.getConfigurationInterface(ValidConfig.class);
        assertNotNull("ConfigMappingInterface should be returned for a @ConfigMapping interface", cfgInfo);
        assertEquals("Prefix should be taken from the annotation", "my.prefix", cfgInfo.getPrefix());
        assertEquals("Naming strategy should be taken from the annotation",
                ConfigMapping.NamingStrategy.KEBAB_CASE, cfgInfo.getNamingStrategy());

        // ----- Negative case: a class that is not a @ConfigMapping interface -----
        ConfigMappingInterface notCfgInfo = ConfigMappingInterface.getConfigurationInterface(NotAConfig.class);
        assertNull("ConfigMappingInterface should be null for a non‑@ConfigMapping type", notCfgInfo);
    }
}
