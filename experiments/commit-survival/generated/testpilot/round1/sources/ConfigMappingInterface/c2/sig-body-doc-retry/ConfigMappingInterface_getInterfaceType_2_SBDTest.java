package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getInterfaceType_2_SBDTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testGetInterfaceType() {
        // Obtain the ConfigMapping annotation from the interface
        ConfigMapping configMapping = MyConfig.class.getAnnotation(ConfigMapping.class);
        assertNotNull("ConfigMapping annotation should be present on MyConfig", configMapping);

        // Create a ConfigMappingInterface instance using the real constructor.
        // The constructor expects an array of parent ConfigMappingInterface objects;
        // we have none, so we pass an empty array.
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                MyConfig.class,
                configMapping,
                new ConfigMappingInterface[0], // no parent interfaces
                NamingStrategy.KEBAB_CASE   // any valid naming strategy
        );

        // Verify that getInterfaceType returns the exact interface class we supplied
        Class<?> result = cmi.getInterfaceType();
        assertNotNull("Result of getInterfaceType() should not be null", result);
        assertEquals("getInterfaceType() should return the original interface class",
                MyConfig.class, result);
    }
}
