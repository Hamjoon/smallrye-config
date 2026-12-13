package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;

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
        // Find a constructor that at least takes (Class, ConfigMapping.NamingStrategy)
        Constructor<?> ctor = Arrays.stream(ConfigMappingInterface.class.getDeclaredConstructors())
                .filter(c -> {
                    Class<?>[] p = c.getParameterTypes();
                    return p.length >= 2
                            && p[0] == Class.class
                            && p[1] == ConfigMapping.NamingStrategy.class;
                })
                .findFirst()
                .orElseThrow(() -> new AssertionError("Suitable ConfigMappingInterface constructor not found"));

        ctor.setAccessible(true);

        // Prepare arguments: first two are mandatory, the rest (if any) are set to null
        Object[] args = new Object[ctor.getParameterCount()];
        args[0] = DummyConfig.class;
        args[1] = ConfigMapping.NamingStrategy.KEBAB_CASE; // any valid enum constant
        for (int i = 2; i < args.length; i++) {
            args[i] = null; // other parameters (e.g., providers) can be null for this test
        }

        // Create the instance
        ConfigMappingInterface mapping = (ConfigMappingInterface) ctor.newInstance(args);

        // The method under test should return the exact class we passed to the constructor
        assertEquals(DummyConfig.class, mapping.getInterfaceType());
    }
}
