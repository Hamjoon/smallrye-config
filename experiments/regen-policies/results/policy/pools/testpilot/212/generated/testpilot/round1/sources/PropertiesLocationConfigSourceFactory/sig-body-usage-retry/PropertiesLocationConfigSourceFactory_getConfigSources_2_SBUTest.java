package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1. Create a temporary properties file with a known key/value pair
        Path tempFile = Files.createTempFile("test", ".properties");
        try {
            Files.writeString(tempFile, "test.key=hello", StandardCharsets.UTF_8);
            URL fileUrl = tempFile.toUri().toURL();

            // 2. Mock ConfigValue to return the file URL as a string
            ConfigValue mockValue = Mockito.mock(ConfigValue.class);
            Mockito.when(mockValue.getValue()).thenReturn(fileUrl.toString());

            // 3. Mock ConfigSourceContext to return the mocked ConfigValue for the expected property name
            ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
            // The property name used by PropertiesLocationConfigSourceFactory is "config.locations"
            Mockito.when(mockContext.getValue("config.locations")).thenReturn(mockValue);

            // 4. Invoke the factory
            PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
            Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

            // 5. Collect the results for easier assertions
            List<ConfigSource> sourceList = new ArrayList<>();
            sources.forEach(sourceList::add);

            // 6. Verify that exactly one ConfigSource was produced
            assertEquals("Exactly one ConfigSource should be created", 1, sourceList.size());

            ConfigSource source = sourceList.get(0);

            // 7. Verify that the ConfigSource can read the property we wrote
            assertEquals("hello", source.getValue("test.key"));

            // 8. Verify that the source reports the correct name (contains the file path)
            assertTrue("ConfigSource name should contain the temporary file path",
                    source.getName().contains(tempFile.toString()));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
