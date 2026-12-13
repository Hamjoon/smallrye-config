package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary properties file
        File tempFile = File.createTempFile("test-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("test.key=hello\n");
        }

        // mock ConfigValue to return the file URL as a string
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn(tempFile.toURI().toString());

        // mock ConfigSourceContext to return the mocked ConfigValue for any key lookup
        // (the factory looks for "config.locations", but using anyString() guarantees the stub works
        // even if the implementation changes the exact key name or performs multiple look‑ups)
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getValue(Mockito.anyString())).thenReturn(mockValue);

        // ----- act -----------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

        // collect into a list for easier assertions
        List<ConfigSource> sourceList = new ArrayList<>();
        sources.forEach(sourceList::add);

        // ----- assert ---------------------------------------------------------
        // we expect at least one ConfigSource (the one we just created)
        assertThat("At least one ConfigSource should be returned", sourceList,
                hasSize(greaterThanOrEqualTo(1)));

        ConfigSource first = sourceList.get(0);
        // the factory creates a PropertiesConfigSource for each location
        assertThat(first, instanceOf(PropertiesConfigSource.class));

        // verify that the property from the file is visible through the ConfigSource
        assertEquals("hello", first.getValue("test.key"));
    }
}
