package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_2_STest {

    @Test
    public void testLoadConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary *.properties file with a known key/value pair
        // -----------------------------------------------------------------
        File tempFile = Files.createTempFile("test-config", ".properties").toFile();
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myvalue\n");
        }

        // --------------------------------------------------------------
        // 2. Build a location string that the loader can understand.
        //    The loader expects a URL, so we use the file URL.
        // --------------------------------------------------------------
        URL locationUrl = tempFile.toURI().toURL();
        String location = locationUrl.toString();

        // --------------------------------------------------------------
        // 3. Create a concrete loader (PropertiesConfigSourceLoader) which
        //    extends AbstractLocationConfigSourceLoader.
        //    The constructor requires a String and an int; we can pass
        //    arbitrary values because the ordinal used for the ConfigSource
        //    is supplied later when invoking the protected method.
        // --------------------------------------------------------------
        PropertiesConfigSourceLoader loader = new PropertiesConfigSourceLoader("test", 0);

        // --------------------------------------------------------------
        // 4. Access the protected method loadConfigSources(String,int) via
        //    reflection, make it accessible and invoke it.
        // --------------------------------------------------------------
        Method loadMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSources", String.class, int.class);
        loadMethod.setAccessible(true);

        int testOrdinal = 123;
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) loadMethod.invoke(loader, location, testOrdinal);

        // --------------------------------------------------------------
        // 5. Verify the result:
        //    * Exactly one ConfigSource is returned.
        //    * The ConfigSource contains the expected property.
        //    * The ordinal of the ConfigSource matches the supplied ordinal.
        // --------------------------------------------------------------
        assertNotNull("Returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the one supplied to the loader", testOrdinal, cs.getOrdinal());
        assertEquals("Property value must match the file content", "myvalue", cs.getValue("my.key"));
        // The name of the ConfigSource is typically the file name; we only assert it is non‑empty.
        assertNotNull("ConfigSource name must not be null", cs.getName());
        assertFalse("ConfigSource name must not be empty", cs.getName().isEmpty());
    }
}
