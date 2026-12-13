package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.Property;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingInterface#getClassName()}.
 */
public class ConfigMappingInterface_getClassName_9_STest {

    @Test
    public void testGetClassName() {
        // a simple interface to be used as the config mapping interface
        interface DummyConfig {}

        // create the ConfigMappingInterface instance – the public constructor requires
        // the class that represents the mapping interface, an array of parent mapping
        // interfaces and an array of properties.  For this test we don't need any parents
        // or properties, so we pass empty arrays.
        ConfigMappingInterface mapping = new ConfigMappingInterface(
                DummyConfig.class,
                new ConfigMappingInterface[0],
                new Property[0]);

        // the method under test should return the fully‑qualified name of the supplied class
        assertEquals(DummyConfig.class.getName(), mapping.getClassName());
    }
}
