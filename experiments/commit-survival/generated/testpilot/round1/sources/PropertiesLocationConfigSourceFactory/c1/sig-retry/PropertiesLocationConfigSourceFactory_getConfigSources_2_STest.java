package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;

/**
 * Tests {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class PropertiesLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair.
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("smallrye-test-", ".properties");
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(tempFile))) {
            writer.println("test.key=value");
        }

        // -----------------------------------------------------------------
        // 2. Tell the factory where to look for properties files via the
        //    SmallRye‑specific system property.
        // -----------------------------------------------------------------
        final String PROP_NAME = "smallrye.config.locations";
        String previous = System.getProperty(PROP_NAME);
        System.setProperty(PROP_NAME, tempFile.toAbsolutePath().toString());

        // -----------------------------------------------------------------
        // 3. Mock a ConfigSourceContext that supplies the current class loader.
        // -----------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getClassLoader())
               .thenReturn(Thread.currentThread().getContextClassLoader());

        // -----------------------------------------------------------------
        // 4. Invoke the factory.
        // -----------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        // -----------------------------------------------------------------
        // 5. Verify that a ConfigSource for the temporary file is present and
        //    that it can read the property we wrote.
        // -----------------------------------------------------------------
        boolean found = false;
        for (ConfigSource cs : sources) {
            // The name of the ConfigSource usually contains the file name.
            if (cs.getName().contains(tempFile.getFileName().toString())) {
                assertThat("ConfigSource should expose the property we wrote",
                           cs.getValue("test.key"), Matchers.equalTo("value"));
                found = true;
                break;
            }
        }
        assertTrue("Expected a ConfigSource for the temporary properties file", found);

        // -----------------------------------------------------------------
        // 6. Clean up – restore the original system property and delete the file.
        // -----------------------------------------------------------------
        if (previous == null) {
            System.clearProperty(PROP_NAME);
        } else {
            System.setProperty(PROP_NAME, previous);
        }
        Files.deleteIfExists(tempFile);
    }
}
