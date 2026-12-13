package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_classPathResource_6_STest {

    @Test
    public void testClassPathResource() throws Exception {
        // --------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------
        final String location = "test.properties";
        final String propertiesContent = "foo=bar\nbaz=qux";

        // Create a temporary file that will act as the class‑path resource
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(propertiesContent);
        }
        URL tempUrl = tempFile.toURI().toURL();

        // Mock a ClassLoader that returns the temporary URL when asked for resources
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(tempUrl));
        Mockito.when(mockLoader.getResources(location)).thenReturn(resources);

        // Some code paths also call getResourceAsStream – provide a harmless stub
        Mockito.when(mockLoader.getResourceAsStream(location))
               .thenReturn(new ByteArrayInputStream(propertiesContent.getBytes()));

        // --------------------------------------------------------------
        // Act
        // --------------------------------------------------------------
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(location, mockLoader);
        Iterable<ConfigSource> sources = provider.getConfigSources(mockLoader);

        // --------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------
        assertNotNull("ConfigSource iterable must not be null", sources);
        Iterator<ConfigSource> iterator = sources.iterator();
        assertTrue("There should be at least one ConfigSource", iterator.hasNext());

        ConfigSource configSource = iterator.next();
        assertEquals("bar", configSource.getValue("foo"));
        assertEquals("qux", configSource.getValue("baz"));
        assertTrue("ConfigSource name should contain the location",
                configSource.getName().contains(location));

        // No more config sources
        assertFalse("There should be only one ConfigSource", iterator.hasNext());
    }
}
