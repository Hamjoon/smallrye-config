package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_SBDTest {

    // a simple dummy configuration interface used only for the test
    private interface DummyConfig {
    }

    @Test
    public void testGetInterfaceType() throws Exception {
        // obtain the (possibly non‑public) constructor of ConfigMappingInterface
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMapping.NamingStrategy.class);
        ctor.setAccessible(true);

        // create an instance supplying the dummy interface and any naming strategy
        ConfigMappingInterface mapping = ctor.newInstance(
                DummyConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE // any valid enum constant
        );

        // the method under test should return the exact class we passed to the constructor
        assertEquals(DummyConfig.class, mapping.getInterfaceType());
    }
}
