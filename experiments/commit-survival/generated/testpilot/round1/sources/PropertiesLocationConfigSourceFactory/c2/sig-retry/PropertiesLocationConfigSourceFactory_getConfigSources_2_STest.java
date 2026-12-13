package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;               // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("test-config", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("test.key=hello-world\n");
        }

        // --------------------------------------------------------------
        // 2. Mock a ConfigSourceContext that supplies the location string
        //    and a class loader (the current thread's context class loader)
        // --------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getClassLoader())
               .thenReturn(Thread.currentThread().getContextClassLoader());
        Mockito.when(context.getValue("smallrye.config.locations", String.class))
               .thenReturn(Optional.of(tempFile.getAbsolutePath()));

        // --------------------------------------------------------------
        // 3. Invoke the factory
        // --------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        // --------------------------------------------------------------
        // 4. Collect the ConfigSources into a list for easier assertions
        // --------------------------------------------------------------
        List<ConfigSource> sourceList = new ArrayList<>();
        sources.forEach(sourceList::add);

        // --------------------------------------------------------------
        // 5. Verify that at least one ConfigSource was created and that it
        //    contains the property we wrote to the temporary file
        // --------------------------------------------------------------
        assertFalse("No ConfigSource was produced", sourceList.isEmpty());

        boolean found = false;
        for (ConfigSource cs : sourceList) {
            String value = cs.getValue("test.key");
            if ("hello-world".equals(value)) {
                found = true;
                // Additional sanity checks (optional)
                assertNotNull("ConfigSource name should not be null", cs.getName());
                assertTrue("ConfigSource ordinal should be positive", cs.getOrdinal() > 0);
                break;
            }
        }
        assertTrue("The expected property 'test.key' was not found in any ConfigSource", found);
    }
}
