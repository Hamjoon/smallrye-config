package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getConfigSources_1_SBUTest {

    @Test
    public void testGetConfigSources() {
        // Arrange: create a mock ConfigSource and a provider that returns it
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        List<ConfigSource> expectedSources = Collections.singletonList(mockSource);
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(expectedSources);

        // Act: invoke the method under test
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        List<ConfigSource> actualSources = provider.getConfigSources(classLoader);

        // Assert: the returned list matches the one supplied to the provider
        assertNotNull("Returned list must not be null", actualSources);
        assertEquals("Returned list size must match", expectedSources.size(), actualSources.size());
        assertSame("Returned ConfigSource must be the same instance supplied", mockSource, actualSources.get(0));
    }
}
