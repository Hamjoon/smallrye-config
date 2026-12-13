package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_resource_5_STest {

    @Test
    public void testResource() throws Exception {
        // --------------------------------------------------------------
        // Arrange – a mock ClassLoader that will return a simple properties
        // file via getResources (the API used by the provider) and also
        // via getResourceAsStream (just to be safe).
        // --------------------------------------------------------------
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String resourceName = "test.properties";
        String propertiesContent = "my.key=myvalue\nanother.key=anotherValue";

        // Write the properties to a temporary file so we can obtain a real URL.
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(propertiesContent.getBytes());
        }

        URL fileUrl = tempFile.toURI().toURL();

        // Mock getResources to return an enumeration containing the file URL.
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(fileUrl));
        Mockito.when(mockClassLoader.getResources(resourceName)).thenReturn(resources);

        // Mock getResourceAsStream as a fallback (the provider may call it).
        InputStream is = new ByteArrayInputStream(propertiesContent.getBytes());
        Mockito.when(mockClassLoader.getResourceAsStream(resourceName)).thenReturn(is);

        // --------------------------------------------------------------
        // Act – create the provider using the static factory method.
        // --------------------------------------------------------------
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(resourceName, mockClassLoader);

        // --------------------------------------------------------------
        // Assert – provider is not null and yields the expected values.
        // --------------------------------------------------------------
        assertNotNull("Provider should not be null", provider);

        Iterable<ConfigSource> sources = provider.getConfigSources(null);
        assertNotNull("Config sources iterable should not be null", sources);

        Iterator<ConfigSource> iterator = sources.iterator();
        assertTrue("There should be at least one ConfigSource", iterator.hasNext());

        ConfigSource configSource = iterator.next();
        assertEquals("myvalue", configSource.getValue("my.key"));
        assertEquals("anotherValue", configSource.getValue("another.key"));

        // Verify that the mock ClassLoader was asked for the correct resource.
        Mockito.verify(mockClassLoader).getResources(resourceName);
        Mockito.verify(mockClassLoader).getResourceAsStream(resourceName);
    }
}
