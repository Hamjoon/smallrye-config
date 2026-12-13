package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // ---------- 1. happy path – a valid location string ----------
        // create a temporary properties file
        Path tempFile = Files.createTempFile("smallrye-test", ".properties");
        Files.writeString(tempFile, "test.key=hello");

        // build a real ConfigValue that returns the file URL
        ConfigValue configValue = ConfigValue.builder()
                .withName("config.locations")
                .withValue(tempFile.toUri().toString())
                .build();

        // mock ConfigSourceContext to return the ConfigValue for the expected key
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getValue("config.locations")).thenReturn(configValue);

        // instantiate the factory and invoke the method under test
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

        // collect the iterable into a list for easier assertions
        List<ConfigSource> sourceList = new ArrayList<>();
        sources.forEach(sourceList::add);

        // we expect at least one ConfigSource (the one we just created)
        assertFalse("Expected at least one ConfigSource", sourceList.isEmpty());

        // the first source should contain the property we wrote
        ConfigSource first = sourceList.get(0);
        assertEquals("hello", first.getValue("test.key"));

        // ---------- 2. edge case – no location defined ----------
        // mock a context that returns null for the location property
        ConfigSourceContext emptyContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(emptyContext.getValue("config.locations")).thenReturn(null);

        Iterable<ConfigSource> emptySources = factory.getConfigSources(emptyContext);
        Iterator<ConfigSource> iterator = emptySources.iterator();

        // the iterable itself must not be null
        assertNotNull("Iterable should not be null", iterator);
        // but it must contain no ConfigSource instances
        assertFalse("Expected no ConfigSource when location is missing", iterator.hasNext());

        // clean up temporary file
        Files.deleteIfExists(tempFile);
    }
}
