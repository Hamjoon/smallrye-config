package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getConfigSources_1_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1. Create a temporary properties file with a known key/value
        File tempFile = File.createTempFile("test-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.prop=hello\n");
        }

        // 2. Convert the file to a URL – this is what the provider will read
        URL configUrl = tempFile.toURI().toURL();

        // 3. Mock a ClassLoader that returns the URL when asked for the config resource
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        // The provider looks for "META-INF/microprofile-config.properties"
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(configUrl));
        Mockito.when(mockCl.getResources("META-INF/microprofile-config.properties"))
               .thenReturn(resources);

        // 4. Exercise the method under test.
        //    The constructor now requires the resource name, a ClassLoader and a flag indicating
        //    whether the resource is optional. We pass the same resource name we mocked above,
        //    the mocked ClassLoader and 'false' (resource is required).
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(
                "META-INF/microprofile-config.properties", mockCl, false);

        List<ConfigSource> sources = provider.getConfigSources(mockCl);

        // 5. Verify that a single ConfigSource was produced and it contains the expected property
        assertNotNull("ConfigSource list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("hello", cs.getValue("my.prop"));
    }
}
