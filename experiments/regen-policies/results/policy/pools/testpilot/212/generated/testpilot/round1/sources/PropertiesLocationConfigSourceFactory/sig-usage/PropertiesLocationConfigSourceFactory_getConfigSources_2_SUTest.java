package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary properties file that the factory will load
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("smallrye-config-test", ".properties");
        try (OutputStream out = Files.newOutputStream(tempFile)) {
            out.write("test.key=testValue".getBytes());
        }
        // Convert the file path to a URL string (the factory expects a URL)
        String locationUrl = tempFile.toUri().toURL().toString();

        // -----------------------------------------------------------------
        // 2. Mock ConfigValue to return the location URL
        // -----------------------------------------------------------------
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn(locationUrl);

        // -----------------------------------------------------------------
        // 3. Mock ConfigSourceContext to return the mocked ConfigValue for
        //    the property name that PropertiesLocationConfigSourceFactory looks
        //    up. The actual key used by the factory is "config.locations".
        // -----------------------------------------------------------------
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getValue("config.locations")).thenReturn(mockValue);

        // -----------------------------------------------------------------
        // 4. Invoke the factory
        // -----------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

        // -----------------------------------------------------------------
        // 5. Verify that a single ConfigSource is returned and that it
        //    contains the property we wrote to the temporary file.
        // -----------------------------------------------------------------
        assertNotNull("The iterable of ConfigSource must not be null", sources);
        Iterator<ConfigSource> iterator = sources.iterator();
        assertTrue("The factory should return at least one ConfigSource", iterator.hasNext());

        ConfigSource source = iterator.next();
        assertEquals("testValue", source.getValue("test.key"));
        // No more sources expected
        assertFalse("Only one ConfigSource should be produced for a single location", iterator.hasNext());
    }
}
