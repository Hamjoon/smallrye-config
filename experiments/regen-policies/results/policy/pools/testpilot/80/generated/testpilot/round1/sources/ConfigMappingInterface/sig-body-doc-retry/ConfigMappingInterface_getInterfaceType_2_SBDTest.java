package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_SBDTest {

    // A simple dummy configuration interface used for the test
    public interface DummyConfig {
    }

    @Test
    public void testGetInterfaceType() throws Exception {
        // Arrange: create the required collaborators (mocks)
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        NamingStrategy namingStrategy = Mockito.mock(NamingStrategy.class);
        ConfigMessages messages = Mockito.mock(ConfigMessages.class);

        // Use reflection to locate a suitable (package‑private) constructor of ConfigMappingInterface.
        // The exact signature may vary between SmallRye Config versions, so we pick the first
        // constructor whose first parameter is assignable from java.lang.Class.
        Constructor<?> ctor = null;
        for (Constructor<?> c : ConfigMappingInterface.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && Class.class.isAssignableFrom(params[0])) {
                ctor = c;
                break;
            }
        }
        if (ctor == null) {
            throw new IllegalStateException("No suitable constructor found for ConfigMappingInterface");
        }
        ctor.setAccessible(true);

        // Build the argument array matching the discovered constructor.
        Object[] args = new Object[ctor.getParameterCount()];
        args[0] = DummyConfig.class;                     // first argument – the interface type
        if (args.length > 1) args[1] = configMapping;    // second argument – ConfigMapping (if present)
        if (args.length > 2) args[2] = namingStrategy;  // third argument – NamingStrategy (if present)
        if (args.length > 3) args[3] = messages;         // fourth argument – ConfigMessages (if present)

        // Act: instantiate ConfigMappingInterface and invoke getInterfaceType()
        ConfigMappingInterface cmi = (ConfigMappingInterface) ctor.newInstance(args);
        Class<?> result = cmi.getInterfaceType();

        // Assert: the returned type must be the same as the one supplied to the constructor
        assertSame(DummyConfig.class, result);
    }
}
