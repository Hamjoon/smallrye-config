package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;               // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertiesLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class PropertiesLocationConfigSourceFactory_getConfigSources_2_SBTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a temporary properties file that the factory will load.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.prop=hello\n");
        }

        // --------------------------------------------------------------------
        // 2. Mock a ConfigSourceContext that returns the location of the file
        //    via the property name used by the factory ("smallrye.config.locations").
        // --------------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getValue("smallrye.config.locations"))
               .thenReturn(tempFile.getAbsolutePath());

        // --------------------------------------------------------------------
        // 3. Invoke the factory.
        // --------------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // --------------------------------------------------------------------
        // 4. Collect the resulting ConfigSource(s) into a list for easier assertions.
        // --------------------------------------------------------------------
        List<ConfigSource> sources = new ArrayList<>();
        for (ConfigSource cs : iterable) {
            sources.add(cs);
        }

        // --------------------------------------------------------------------
        // 5. Verify that exactly one ConfigSource was produced and that it
        //    correctly reads the property from the temporary file.
        // --------------------------------------------------------------------
        assertThat(sources, Matchers.hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("my.prop"), Matchers.equalTo("hello"));
        assertThat(cs.getName(), Matchers.containsString(tempFile.getAbsolutePath()));
    }
}
