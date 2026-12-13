package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_10_STest {

    @Test
    public void testGetNamingStrategy() {
        // Create an anonymous implementation of the ConfigMappingInterface.
        // The interface provides a default implementation for getNamingStrategy()
        // which should return the default naming strategy defined by SmallRye Config.
        ConfigMappingInterface mapping = new ConfigMappingInterface() {
            // no override – use the default implementation
        };

        // According to SmallRye Config the default naming strategy is KEBAB_CASE.
        NamingStrategy expected = NamingStrategy.KEBAB_CASE;
        NamingStrategy actual = mapping.getNamingStrategy();

        assertEquals("The default naming strategy should be KEBAB_CASE", expected, actual);
    }
}
