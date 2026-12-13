package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getConfigSources_1_SBTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // Create a mock ConfigSource
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        // Instantiate the provider using the constructor that the class actually provides
        // (String name, ClassLoader classLoader, boolean optional)
        // The concrete values are not important for this test, so we can pass null / defaults.
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(null, Thread.currentThread().getContextClassLoader(), false);

        // Use reflection to inject our own list of ConfigSource instances
        Field field = PropertiesConfigSourceProvider.class.getDeclaredField("configSources");
        field.setAccessible(true);
        List<ConfigSource> injectedList = Collections.singletonList(mockSource);
        field.set(provider, injectedList);

        // Call the method under test
        List<ConfigSource> result = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // Verify that the returned list is exactly the one we injected
        assertSame("The returned list should be the same instance that was injected", injectedList, result);
        assertEquals("The list should contain exactly one ConfigSource", 1, result.size());
        assertSame("The ConfigSource in the list should be the mock we injected", mockSource, result.get(0));
    }
}
