package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 *
 * The default implementation of {@code getProperties()} in the
 * {@code ConfigurableConfigSource} interface is expected to return an
 * empty, non‑null map when the concrete implementation does not override it.
 */
public class ConfigurableConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Minimal ConfigSourceFactory – the source does not need any real factories,
        // it only has to satisfy the constructor contract.
        ConfigSourceFactory dummyFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader,
                                                            Map<String, String> properties) {
                return Collections.emptyList();
            }

            @Override
            public ConfigSource getConfigSource(ClassLoader classLoader,
                                                Map<String, String> properties) {
                return null;
            }
        };

        // Create a minimal ConfigurableConfigSource that does NOT override getProperties().
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                // No values are provided for this test source.
                return null;
            }
        };

        // Invoke the method under test.
        Map<String, String> properties = source.getProperties();

        // Verify that the returned map is non‑null and empty, as per the default contract.
        org.junit.Assert.assertNotNull("The properties map should never be null", properties);
        org.junit.Assert.assertTrue("The default properties map should be empty", properties.isEmpty());
    }
}
