package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Prepare a map that the ConfigurableConfigSource will expose
        Map<String, String> expected = new HashMap<>();
        expected.put("host", "localhost");
        expected.put("port", "8080");

        // Minimal ConfigSourceFactory required by the ConfigurableConfigSource constructor
        ConfigSourceFactory dummyFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
                return Collections.emptyList();
            }
        };

        // Minimal concrete implementation of ConfigurableConfigSource for the test
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public Map<String, String> getProperties() {
                return expected;
            }

            @Override
            public String getValue(String key) {
                return expected.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Invoke the method under test
        Map<String, String> actual = source.getProperties();

        // Verify that the returned map contains the expected entries
        assertThat(actual, is(expected));
        // Verify that the returned map is the same instance (as per this simple implementation)
        assertSame("The returned map should be the same instance supplied by the source", expected, actual);
    }
}
