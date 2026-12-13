package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_STest {

    // A dummy config‑mapping interface used for the test
    @ConfigMapping(prefix = "my")
    private static interface MyConfig {
    }

    @Test
    public void testGetInterfaceType() {
        // Mock the ConfigMapping annotation – only the prefix is needed for the constructor
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        Mockito.when(configMapping.prefix()).thenReturn("my");

        ConfigMappingInterface cmi = null;
        try {
            // The constructor now has an additional ConfigMessages argument (added in newer SmallRye Config versions)
            java.lang.reflect.Constructor<ConfigMappingInterface> ctor =
                    ConfigMappingInterface.class.getDeclaredConstructor(
                            Class.class,
                            ConfigMapping.class,
                            NamingStrategy.class,
                            ConfigMessages.class);
            ctor.setAccessible(true);
            cmi = ctor.newInstance(
                    MyConfig.class,
                    configMapping,
                    NamingStrategy.KEBAB_CASE,
                    ConfigMessages.get());
        } catch (Exception e) {
            fail("Failed to instantiate ConfigMappingInterface: " + e);
        }

        assertNotNull("ConfigMappingInterface instance should not be null", cmi);
        assertEquals("The interface type returned should match the original interface",
                MyConfig.class, cmi.getInterfaceType());
    }
}
