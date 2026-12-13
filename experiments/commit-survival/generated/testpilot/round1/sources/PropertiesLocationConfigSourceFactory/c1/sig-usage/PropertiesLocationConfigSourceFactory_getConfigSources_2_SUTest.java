package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary properties file
        Path tempFile = Files.createTempFile("test", ".properties");
        try (OutputStream out = Files.newOutputStream(tempFile)) {
            out.write("foo=bar\nbaz=qux".getBytes());
        }
        // ensure the file will be removed after the test
        tempFile.toFile().deleteOnExit();

        // mock ConfigValue to return the file URL
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn(tempFile.toUri().toString());

        // mock ConfigSourceContext to return the mocked ConfigValue for the expected key
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getValue("config.locations")).thenReturn(mockValue);
        // the factory also checks "config.url" – return null for it
        Mockito.when(mockContext.getValue("config.url")).thenReturn(null);

        // ----- act -----------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(mockContext);

        // ----- assert ---------------------------------------------------------
        // collect the iterable into a list for easier assertions
        List<ConfigSource> sourceList = new ArrayList<>();
        for (ConfigSource cs : sources) {
            sourceList.add(cs);
        }

        assertThat("Exactly one ConfigSource should be produced", sourceList, hasSize(1));
        ConfigSource cs = sourceList.get(0);
        assertTrue("ConfigSource should be a PropertiesConfigSource", cs instanceof PropertiesConfigSource);
        PropertiesConfigSource pcs = (PropertiesConfigSource) cs;

        // verify that the properties from the file are present
        assertThat(pcs.getProperties(), allOf(
                hasEntry("foo", "bar"),
                hasEntry("baz", "qux")
        ));

        // the name of the source should contain the file name (implementation detail)
        assertThat(pcs.getName(), containsString(tempFile.getFileName().toString()));
    }
}
