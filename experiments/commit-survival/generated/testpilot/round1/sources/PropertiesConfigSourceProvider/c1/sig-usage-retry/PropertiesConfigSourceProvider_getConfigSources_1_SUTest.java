package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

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
        // 1. Create a temporary properties file with a known key/value.
        File tempFile = File.createTempFile("microprofile-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("test.key=value\n");
        }

        // 2. Build a URL that points to the temporary file.
        final URL propertiesUrl = tempFile.toURI().toURL();

        // 3. Create a custom ClassLoader that returns the URL when the provider asks for the
        //    standard MicroProfile config resource name.
        ClassLoader customClassLoader = new ClassLoader(PropertiesConfigSourceProvider_getConfigSources_1_SUTest.class.getClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if ("META-INF/microprofile-config.properties".equals(name) ||
                    "microprofile-config.properties".equals(name)) {
                    return Collections.enumeration(Collections.singletonList(propertiesUrl));
                }
                return super.getResources(name);
            }
        };

        // 4. Invoke the method under test.
        // The constructor now requires (String location, ClassLoader classLoader, boolean optional)
        // We pass the default location used by the provider, the custom class loader and 'false'
        // for the optional flag (meaning the resource is required).
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("META-INF/microprofile-config.properties", customClassLoader, false);
        List<ConfigSource> configSources = provider.getConfigSources(customClassLoader);

        // 5. Verify that at least one ConfigSource was returned.
        assertNotNull("ConfigSources list must not be null", configSources);
        assertFalse("ConfigSources list must contain at least one element", configSources.isEmpty());

        // 6. Find the ConfigSource that contains our test key.
        ConfigSource found = null;
        for (ConfigSource cs : configSources) {
            if (cs.getValue("test.key") != null) {
                found = cs;
                break;
            }
        }
        assertNotNull("A ConfigSource containing 'test.key' should be present", found);
        assertEquals("The value of 'test.key' should match the file content", "value", found.getValue("test.key"));
    }
}
