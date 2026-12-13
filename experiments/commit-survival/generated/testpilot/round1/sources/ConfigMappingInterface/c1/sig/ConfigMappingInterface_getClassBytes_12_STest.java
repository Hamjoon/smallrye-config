package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassBytes_12_STest {

    // A minimal config‑mapping interface used only for the test.
    @ConfigMapping
    interface DummyConfig {
        String name();
    }

    @Test
    public void testGetClassBytes() throws Exception {
        // Mock the collaborators required by the ConfigMappingInterface constructor.
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE;
        ConfigMessages messages = Mockito.mock(ConfigMessages.class);

        // Use reflection to obtain the (package‑private) constructor of ConfigMappingInterface.
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMapping.class,
                        ConfigMapping.NamingStrategy.class, ConfigMessages.class);
        ctor.setAccessible(true);

        // Create the instance under test.
        ConfigMappingInterface cmi = ctor.newInstance(DummyConfig.class, configMapping,
                namingStrategy, messages);

        // Invoke the method under test.
        byte[] classBytes = cmi.getClassBytes();

        // Verify that a non‑null, non‑empty byte array is returned.
        assertNotNull("Class bytes should not be null", classBytes);
        assertTrue("Class bytes should contain data", classBytes.length > 0);
    }
}
