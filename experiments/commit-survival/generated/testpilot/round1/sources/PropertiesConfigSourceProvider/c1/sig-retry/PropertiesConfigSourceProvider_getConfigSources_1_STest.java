package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link PropertiesConfigSourceProvider#getConfigSources(ClassLoader)}.
 */
public class PropertiesConfigSourceProvider_getConfigSources_1_STest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("test-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("myKey=myValue\n");
        }
        URL tempUrl = tempFile.toURI().toURL();

        // -----------------------------------------------------------------
        // 2. Mock a ClassLoader that returns the URL of the temporary file
        //    when getResources is called (the actual resource name is not
        //    important for this unit test – we accept any string).
        // -----------------------------------------------------------------
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResources(Mockito.anyString()))
               .thenReturn(Collections.enumeration(Collections.singletonList(tempUrl)));

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        // The constructor of PropertiesConfigSourceProvider now requires
        // (String name, ClassLoader classLoader, boolean optional).
        // We can pass an empty name, the mocked class loader, and 'false'
        // for the optional flag.
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("", mockClassLoader, false);
        List<ConfigSource> configSources = provider.getConfigSources(mockClassLoader);

        // -----------------------------------------------------------------
        // 4. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("ConfigSources list must not be null", configSources);
        assertThat("Exactly one ConfigSource should be discovered", configSources, hasSize(1));

        ConfigSource cs = configSources.get(0);
        assertThat("ConfigSource should contain the expected property key",
                cs.getProperties().keySet(), hasItem("myKey"));
        assertEquals("The value for 'myKey' must match the file content",
                "myValue", cs.getValue("myKey"));
        // Ordinal is implementation‑specific; we only assert it is a non‑negative integer.
        assertThat("Ordinal should be non‑negative", cs.getOrdinal(), greaterThanOrEqualTo(0));
    }
}
