package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create two temporary property files with distinct content
        // -----------------------------------------------------------------
        File file1 = File.createTempFile("test1", ".properties");
        File file2 = File.createTempFile("test2", ".properties");
        file1.deleteOnExit();
        file2.deleteOnExit();

        writeProperty(file1, "key.one", "valueOne");
        writeProperty(file2, "key.two", "valueTwo");

        // -----------------------------------------------------------------
        // 2. Mock ConfigValue to return a comma‑separated list of the file URLs
        // -----------------------------------------------------------------
        String locations = "file:" + file1.getAbsolutePath() + ",file:" + file2.getAbsolutePath();

        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getValue()).thenReturn(locations);

        // -----------------------------------------------------------------
        // 3. Mock ConfigSourceContext – the factory looks up the key
        //    "config.locations" (the default key used by SmallRye)
        // -----------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getValue("config.locations")).thenReturn(configValue);
        // any other key should return null
        Mockito.when(context.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return "config.locations".equals(key) ? configValue : null;
        });

        // -----------------------------------------------------------------
        // 4. Invoke the factory
        // -----------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // -----------------------------------------------------------------
        // 5. Collect results and perform assertions
        // -----------------------------------------------------------------
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // we expect exactly two config sources – one per file
        assertThat(sources, hasSize(2));

        // each source must be a PropertiesConfigSource and contain the expected key/value
        boolean foundKeyOne = false;
        boolean foundKeyTwo = false;

        for (ConfigSource cs : sources) {
            assertTrue(cs instanceof PropertiesConfigSource);
            String valOne = cs.getValue("key.one");
            String valTwo = cs.getValue("key.two");
            if ("valueOne".equals(valOne)) {
                foundKeyOne = true;
            }
            if ("valueTwo".equals(valTwo)) {
                foundKeyTwo = true;
            }
        }

        assertTrue("Properties from first file should be present", foundKeyOne);
        assertTrue("Properties from second file should be present", foundKeyTwo);
    }

    private void writeProperty(File file, String key, String value) throws IOException {
        Properties props = new Properties();
        props.setProperty(key, value);
        try (FileWriter writer = new FileWriter(file)) {
            props.store(writer, null);
        }
    }
}
