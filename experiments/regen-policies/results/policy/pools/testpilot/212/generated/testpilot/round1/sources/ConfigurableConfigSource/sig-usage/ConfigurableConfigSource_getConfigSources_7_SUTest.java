package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_SUTest {

    @Test
    public void testGetConfigSources() {
        // Create a minimal ConfigurableConfigSource implementation that relies on the default
        // getConfigSources(ConfigSourceContext) implementation (which should return an empty list).
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return "test-configurable-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // Mock the ConfigSourceContext – the default implementation does not use it,
        // but we provide a mock to satisfy the method signature.
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);

        // Invoke the method under test.
        Iterable<ConfigSource> configSources = source.getConfigSources(context);

        // Verify that the result is non‑null and empty (the expected default behaviour).
        assertNotNull("The returned Iterable must not be null", configSources);
        assertThat("Default getConfigSources should return an empty collection",
                configSources, iterableWithSize(0));
    }
}
