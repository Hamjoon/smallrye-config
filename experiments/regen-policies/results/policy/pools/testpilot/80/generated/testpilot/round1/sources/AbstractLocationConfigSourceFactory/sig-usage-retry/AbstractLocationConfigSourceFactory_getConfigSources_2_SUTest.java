package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.ConfigSourceContext; // <-- corrected import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_SUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a temporary properties file that will be used as the
        //    location pointed to by the configuration value.
        // ------------------------------------------------------------
        Path tempFile = Files.createTempFile("test", ".properties");
        Files.writeString(tempFile, "my.key=myvalue");
        URL fileUrl = tempFile.toUri().toURL();

        // ------------------------------------------------------------
        // 2. Mock the ConfigValue that the factory will read from the
        //    ConfigSourceContext.  Only getValue() is required for the
        //    factory's logic.
        // ------------------------------------------------------------
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn(fileUrl.toString());

        // ------------------------------------------------------------
        // 3. Mock the ConfigSourceContext to return the above ConfigValue
        //    when the factory asks for the property "test.locations".
        // ------------------------------------------------------------
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(mockContext.getValue("test.locations")).thenReturn(mockValue);

        // ------------------------------------------------------------
        // 4. Provide a concrete implementation of the abstract factory.
        //    The factory reads the property name defined by
        //    getLocationPropertyName() and creates a PropertiesConfigSource
        //    for each URL it discovers.
        // ------------------------------------------------------------
        AbstractLocationConfigSourceFactory factory = new AbstractLocationConfigSourceFactory() {
            @Override
            protected String getLocationPropertyName() {
                return "test.locations";
            }

            @Override
            protected ConfigSource createConfigSource(URL url) throws IOException {
                // The real implementation would handle many source types;
                // for the test we simply delegate to PropertiesConfigSource.
                return new PropertiesConfigSource(url);
            }
        };

        // ------------------------------------------------------------
        // 5. Invoke the method under test.
        // ------------------------------------------------------------
        Iterable<ConfigSource> iterable = factory.getConfigSources(mockContext);
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // ------------------------------------------------------------
        // 6. Verify the result.
        // ------------------------------------------------------------
        assertThat("Exactly one ConfigSource should be produced", sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertEquals("The property from the temporary file must be readable",
                "myvalue", cs.getValue("my.key"));

        // ------------------------------------------------------------
        // 7. Clean up the temporary file.
        // ------------------------------------------------------------
        Files.deleteIfExists(tempFile);
    }
}
