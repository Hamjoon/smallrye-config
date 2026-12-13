package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // ----- create two temporary property files -----
        Path file1 = Files.createTempFile("test1", ".properties");
        Path file2 = Files.createTempFile("test2", ".properties");
        try (OutputStream out = Files.newOutputStream(file1)) {
            out.write("key1=value1".getBytes());
        }
        try (OutputStream out = Files.newOutputStream(file2)) {
            out.write("key2=value2".getBytes());
        }

        // ----- build the comma‑separated location string -----
        String locations = file1.toUri().toString() + "," + file2.toUri().toString();

        // ----- mock ConfigValue (MicroProfile API) -----
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getValue()).thenReturn(locations);

        // ----- mock ConfigSourceContext -----
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getValue("config.locations")).thenReturn(configValue);

        // ----- invoke the factory -----
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // ----- collect results -----
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // ----- assertions -----
        assertEquals("Two config sources should be created", 2, sources.size());

        // each source must be a PropertiesConfigSource and contain the expected key/value
        boolean foundKey1 = false;
        boolean foundKey2 = false;
        for (ConfigSource cs : sources) {
            assertTrue("ConfigSource should be a PropertiesConfigSource", cs instanceof PropertiesConfigSource);
            if ("value1".equals(cs.getValue("key1"))) {
                foundKey1 = true;
            }
            if ("value2".equals(cs.getValue("key2"))) {
                foundKey2 = true;
            }
        }
        assertTrue("First properties file should be loaded (key1)", foundKey1);
        assertTrue("Second properties file should be loaded (key2)", foundKey2);

        // ----- clean up temporary files -----
        Files.deleteIfExists(file1);
        Files.deleteIfExists(file2);
    }
}
