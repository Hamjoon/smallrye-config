package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getFactory()}.
 */
public class ConfigurableConfigSource_getFactory_6_STest {

    @Test
    public void testGetFactory() {
        // Arrange: create mocks for the delegate ConfigSource and the ConfigSourceFactory
        ConfigSource mockDelegate = Mockito.mock(ConfigSource.class);
        ConfigSourceFactory mockFactory = Mockito.mock(ConfigSourceFactory.class);

        // Act: create a ConfigurableConfigSource with the mocked factory
        ConfigurableConfigSource configurable = new ConfigurableConfigSource(mockDelegate, mockFactory);

        // Assert: the factory returned by getFactory() is the same instance that was supplied
        ConfigSourceFactory returnedFactory = configurable.getFactory();
        assertSame("The factory returned by getFactory() should be the one supplied at construction",
                mockFactory, returnedFactory);
    }
}
