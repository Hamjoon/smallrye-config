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

        // -----------------------------------------------------------------
        // Find a suitable (package‑private) constructor of ConfigMappingInterface.
        // The exact signature may change between SmallRye Config versions, so
        // we look for a constructor whose first four parameters are compatible
        // with the objects we have prepared above. Any additional parameters are
        // filled with null.
        // -----------------------------------------------------------------
        Constructor<?>[] constructors = ConfigMappingInterface.class.getDeclaredConstructors();
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : constructors) {
            Class<?>[] paramTypes = ctor.getParameterTypes();
            if (paramTypes.length >= 4
                    && paramTypes[0].isAssignableFrom(Class.class)
                    && paramTypes[1].isAssignableFrom(ConfigMapping.class)
                    && paramTypes[2].isAssignableFrom(ConfigMapping.NamingStrategy.class)
                    && paramTypes[3].isAssignableFrom(ConfigMessages.class)) {
                targetCtor = ctor;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable ConfigMappingInterface constructor", targetCtor);
        targetCtor.setAccessible(true);

        // Build the argument array – first four are our mocks, the rest are null.
        Class<?>[] paramTypes = targetCtor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        args[0] = DummyConfig.class;
        args[1] = configMapping;
        args[2] = namingStrategy;
        args[3] = messages;
        for (int i = 4; i < args.length; i++) {
            args[i] = null; // safe default for any extra parameters
        }

        // Create the instance under test.
        ConfigMappingInterface cmi = (ConfigMappingInterface) targetCtor.newInstance(args);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        byte[] classBytes = cmi.getClassBytes();

        // Verify that a non‑null, non‑empty byte array is returned.
        assertNotNull("Class bytes should not be null", classBytes);
        assertTrue("Class bytes should contain data", classBytes.length > 0);
    }
}
