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
        // Arrange: create a mock factory
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);

        // Create a mock ConfigurableConfigSource that calls real methods
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to inject the mock factory into the private 'factory' field
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(source, mockFactory);

        // Act: retrieve the factory via the method under test
        ConfigSourceFactory returnedFactory = source.getFactory();

        // Assert: the returned factory should be the same instance we injected
        assertSame("getFactory() should return the factory that was set", mockFactory, returnedFactory);
    }
}
