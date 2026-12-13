package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableConfigSource#getFactory()}.
 */
public class ConfigurableConfigSource_getFactory_6_SBTest {

    @Test
    public void testGetFactory() throws Exception {
        // Create a mock factory that will be returned by the ConfigurableConfigSource
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);

        // Create a ConfigurableConfigSource instance that calls real methods.
        // All abstract methods are left unimplemented because we never invoke them.
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to inject the mock factory into the private 'factory' field.
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(source, mockFactory);

        // Verify that getFactory() returns the same instance we injected.
        ConfigSourceFactory returned = source.getFactory();
        assertSame("The factory returned by getFactory() should be the one injected via reflection",
                mockFactory, returned);
    }
}
