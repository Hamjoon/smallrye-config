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

        // Use reflection to access the package‑private constructor of ConfigMappingInterface
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMapping.class, NamingStrategy.class, ConfigMessages.class);
        ctor.setAccessible(true);

        // Act: instantiate ConfigMappingInterface and invoke getInterfaceType()
        ConfigMappingInterface cmi = ctor.newInstance(DummyConfig.class, configMapping, namingStrategy, messages);
        Class<?> result = cmi.getInterfaceType();

        // Assert: the returned type must be the same as the one supplied to the constructor
        assertSame(DummyConfig.class, result);
    }
}
