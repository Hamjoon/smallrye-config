package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SUTest {

    private Path tempFile;

    /**
     * Creates a temporary {@code .properties} file that contains a single key/value pair.
     */
    private Path createTempPropertiesFile() throws IOException {
        Path file = Files.createTempFile("smallrye-config-test", ".properties");
        try (OutputStream out = Files.newOutputStream(file)) {
            out.write("test.key=testValue".getBytes());
        }
        return file;
    }

    @After
    public void cleanUp() throws IOException {
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void testGetConfigSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary properties file that the factory will load
        // -----------------------------------------------------------------
        tempFile = createTempPropertiesFile();
        URL locationUrl = tempFile.toUri().toURL();

        // -----------------------------------------------------------------
        // 2. Build a real ConfigValue that returns the location URL
        // -----------------------------------------------------------------
        ConfigValue configValue = ConfigValue.builder()
                .withName("config.locations")
                .withValue(locationUrl.toString())
                .withSourceName("test")
                .withSourceOrdinal(100)
                .build();

        // -----------------------------------------------------------------
        // 3. Mock ConfigSourceContext to return the ConfigValue for the key
        //    that PropertiesLocationConfigSourceFactory looks up.
        // -----------------------------------------------------------------
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getValue("config.locations")).thenReturn(configValue);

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
