package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingInterface#getClassName()}.
 */
public class ConfigMappingInterface_getClassName_9_STest {

    @Test
    public void testGetClassName() {
        // a simple class to be used as the config mapping interface
        class DummyConfig {}

        // create the ConfigMappingInterface instance – the public constructor takes the
        // class that represents the mapping interface and a naming strategy.
        ConfigMappingInterface mapping = new ConfigMappingInterface(
                DummyConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE);

        // the method under test should return the fully‑qualified name of the supplied class
        assertEquals(DummyConfig.class.getName(), mapping.getClassName());
    }
}
