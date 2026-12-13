package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Iterator;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_resource_5_STest {

    @Test
    public void testResource() {
        // Arrange – a mock ClassLoader that will return a simple properties file
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String resourceName = "test.properties";
        String propertiesContent = "my.key=myvalue\nanother.key=anotherValue";
        InputStream is = new ByteArrayInputStream(propertiesContent.getBytes());

        Mockito.when(mockClassLoader.getResourceAsStream(resourceName)).thenReturn(is);

        // Act – create the provider using the static factory method
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(resourceName, mockClassLoader);

        // Assert – provider is not null
        assertNotNull("Provider should not be null", provider);

        // The provider implements ConfigSourceProvider; retrieve the config sources
        Iterable<ConfigSource> sources = provider.getConfigSources(null);
        assertNotNull("Config sources iterable should not be null", sources);

        // There should be at least one ConfigSource and it must contain the expected keys/values
        Iterator<ConfigSource> iterator = sources.iterator();
        assertTrue("There should be at least one ConfigSource", iterator.hasNext());

        ConfigSource configSource = iterator.next();
        assertEquals("myvalue", configSource.getValue("my.key"));
        assertEquals("anotherValue", configSource.getValue("another.key"));

        // Verify that the mock ClassLoader was asked for the correct resource
        Mockito.verify(mockClassLoader).getResourceAsStream(resourceName);
    }
}
