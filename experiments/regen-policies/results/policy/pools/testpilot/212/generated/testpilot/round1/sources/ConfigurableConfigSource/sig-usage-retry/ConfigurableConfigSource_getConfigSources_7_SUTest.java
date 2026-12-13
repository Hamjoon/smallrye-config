package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_SUTest {

    @Test
    public void testGetConfigSources() {
        // Create a minimal ConfigurableConfigSource implementation that relies on the default
        // getConfigSources() implementation (which should return an empty list).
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

        // Invoke the method under test. In the version of SmallRye Config used for the test,
        // the default implementation does not require a ConfigSourceContext argument.
        Iterable<ConfigSource> configSources = source.getConfigSources();

        // Verify that the result is non‑null and empty (the expected default behaviour).
        assertNotNull("The returned Iterable must not be null", configSources);
        assertThat("Default getConfigSources should return an empty collection",
                configSources, iterableWithSize(0));
    }
}
