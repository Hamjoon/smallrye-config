package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_STest {

    // A concrete factory that simply creates a ConfigSource whose name contains the location string.
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        @Override
        protected Iterable<ConfigSource> getConfigSources(String location, ConfigSourceContext context) {
            ConfigSource source = new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String key) {
                    return null;
                }

                @Override
                public String getName() {
                    return "source-" + location;
                }

                @Override
                public int getOrdinal() {
                    return 100;
                }
            };
            return Collections.singletonList(source);
        }
    }

    @Test
    public void testGetConfigSources() {
        // Mock the ConfigSourceContext to return a comma‑separated list of locations.
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getValue("config.locations", String.class)).thenReturn("alpha, beta");

        // Invoke the factory.
        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // Collect the results for easier assertions.
        List<ConfigSource> result = new ArrayList<>();
        for (ConfigSource cs : iterable) {
            result.add(cs);
        }

        // Verify that we got exactly two ConfigSources, one for each location.
        assertEquals("Expected two config sources", 2, result.size());

        // Preserve the order defined by the split (alpha then beta).
        assertEquals("source-alpha", result.get(0).getName());
        assertEquals("source-beta", result.get(1).getName());
    }
}
