package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("test-config", ".properties");
        Files.writeString(tempFile, "foo=bar\n");

        // Build the location string expected by the factory (file URI)
        String location = tempFile.toUri().toString(); // e.g. "file:/tmp/....properties"

        // -----------------------------------------------------------------
        // 2. Mock ConfigSourceContext to return the location via ConfigValue
        // -----------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getValue()).thenReturn(location);
        Mockito.when(context.getValue("smallrye.config.locations")).thenReturn(configValue);
        Mockito.when(context.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());

        // -----------------------------------------------------------------
        // 3. Invoke the factory
        // -----------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // -----------------------------------------------------------------
        // 4. Collect the results and perform assertions
        // -----------------------------------------------------------------
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // At least one ConfigSource must be produced
        assertThat("No ConfigSource was produced", sources, is(not(empty())));

        // Find the ConfigSource that originates from our temporary file
        ConfigSource fileSource = sources.stream()
                .filter(cs -> cs.getName().contains(tempFile.getFileName().toString()))
                .findFirst()
                .orElse(null);

        assertNotNull("ConfigSource for the temporary file was not found", fileSource);
        assertEquals("Property value mismatch", "bar", fileSource.getValue("foo"));

        // Clean up the temporary file
        Files.deleteIfExists(tempFile);
    }
}
