package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_SDTest {

    // A simple configuration interface used for the test
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    @Test
    public void testGetInterfaceType() throws Exception {
        // Obtain the (non‑public) constructor of ConfigMappingInterface
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMapping.NamingStrategy.class, List.class);
        ctor.setAccessible(true);

        // Create an instance with the dummy interface type
        ConfigMappingInterface configMappingInterface = ctor.newInstance(
                DummyConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE,
                Collections.emptyList());

        // Verify that getInterfaceType() returns the expected class
        assertEquals(DummyConfig.class, configMappingInterface.getInterfaceType());
    }
}
