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

public class PropertiesConfigSourceProvider_getConfigSources_1_SBUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1. Create a temporary properties file with a known key/value.
        File tempFile = File.createTempFile("microprofile-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("test.key=hello\n");
        }

        // 2. Mock a ClassLoader to return the URL of the temporary file when asked for the config resource.
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        URL resourceUrl = tempFile.toURI().toURL();
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(resourceUrl));
        Mockito.when(mockClassLoader.getResources("META-INF/microprofile-config.properties"))
               .thenReturn(resources);

        // 3. Instantiate the provider using the constructor that matches the current API.
        //    The first argument is the resource name that the provider should look for,
        //    the second is the class loader to use, and the third indicates whether the
        //    resource is optional (false = required).
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("META-INF/microprofile-config.properties",
                                                   mockClassLoader,
                                                   false);

        // 4. Invoke the provider.
        List<ConfigSource> configSources = provider.getConfigSources(mockClassLoader);

        // 5. Verify that a single ConfigSource is returned and it contains the expected property.
        assertNotNull("ConfigSources list must not be null", configSources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, configSources.size());

        ConfigSource cs = configSources.get(0);
        assertEquals("hello", cs.getValue("test.key"));
    }
}
