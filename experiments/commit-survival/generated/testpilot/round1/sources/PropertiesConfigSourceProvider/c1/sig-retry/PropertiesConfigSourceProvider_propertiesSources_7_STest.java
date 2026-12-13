package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;

/**
 * Tests for {@link PropertiesConfigSourceProvider#propertiesSources(String, ClassLoader)}.
 */
public class PropertiesConfigSourceProvider_propertiesSources_7_STest {

    @Test
    public void testPropertiesSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("testProperties", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("sample.key=sampleValue\n");
        }

        // -----------------------------------------------------------------
        // 2. Build a ClassLoader that can locate the temporary file as a resource.
        //    The file must be reachable via its *parent* directory.
        // -----------------------------------------------------------------
        URL parentUrl = tempFile.getParentFile().toURI().toURL();
        try (URLClassLoader testClassLoader = new URLClassLoader(new URL[] { parentUrl }, null)) {

            // -----------------------------------------------------------------
            // 3. Invoke the method under test.
            // -----------------------------------------------------------------
            List<ConfigSource> sources = PropertiesConfigSourceProvider
                    .propertiesSources(tempFile.getName(), testClassLoader);

            // -----------------------------------------------------------------
            // 4. Verify the result.
            // -----------------------------------------------------------------
            assertNotNull("The returned list must not be null", sources);
            assertThat("Exactly one ConfigSource should be produced", sources, hasSize(1));

            ConfigSource configSource = sources.get(0);
            // The name of the ConfigSource is implementation‑specific; we only assert that it
            // contains the file name so that the test is robust across SmallRye versions.
            assertThat("ConfigSource name should contain the file name",
                    configSource.getName(), containsString(tempFile.getName()));

            // Verify that the property we wrote can be read back via the ConfigSource.
            assertEquals("sampleValue", configSource.getValue("sample.key"));
        }
    }
}
