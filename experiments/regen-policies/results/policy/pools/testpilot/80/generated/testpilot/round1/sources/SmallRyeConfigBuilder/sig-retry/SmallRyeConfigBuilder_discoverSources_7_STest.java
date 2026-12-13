package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceLoader;               // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverSources_7_STest {

    // Simple ConfigSource implementation used for the test
    static class TestConfigSource implements ConfigSource {
        private final Map<String, String> properties = Collections.emptyMap();

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public String getName() {
            return "test-source";
        }

        @Override
        public int getOrdinal() {
            // High ordinal to make it easy to spot
            return 500;
        }
    }

    // ConfigSourceLoader that returns the TestConfigSource
    static class TestConfigSourceLoader implements ConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(ClassLoader classLoader) {
            return Collections.singletonList(new TestConfigSource());
        }
    }

    @Test
    public void testDiscoverSources() {
        // Build a SmallRyeConfigBuilder and register the custom loader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addConfigSourceLoader(new TestConfigSourceLoader());

        // Invoke the method under test
        List<ConfigSource> discovered = builder.discoverSources();

        // Basic sanity checks
        assertNotNull("discoverSources() must not return null", discovered);
        assertFalse("discoverSources() must return at least one source", discovered.isEmpty());

        // Verify that our custom TestConfigSource is present
        boolean found = false;
        for (ConfigSource cs : discovered) {
            if ("test-source".equals(cs.getName())) {
                found = true;
                assertTrue("The discovered source should be an instance of TestConfigSource",
                        cs instanceof TestConfigSource);
                // Ordinal should match what we defined
                assertEquals(500, cs.getOrdinal());
                break;
            }
        }
        assertTrue("Custom TestConfigSource should be discovered", found);
    }
}
