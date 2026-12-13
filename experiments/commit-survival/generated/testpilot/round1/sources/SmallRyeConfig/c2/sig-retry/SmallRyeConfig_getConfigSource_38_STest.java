package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSource_38_STest {

    // Simple ConfigSource implementation for testing
    private static class TestConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> props;

        TestConfigSource(String name, Map<String, String> props) {
            this.name = name;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // Use a low ordinal to avoid interference with default sources
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    @Test
    public void testGetConfigSource() {
        // Prepare a test config source
        String sourceName = "my-test-source";
        Map<String, String> data = new HashMap<>();
        data.put("key1", "value1");
        ConfigSource testSource = new TestConfigSource(sourceName, data);

        // Build a SmallRyeConfig that only contains our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // add our source (use the var‑args version that is guaranteed to exist)
                .addConfigSources(testSource)
                // optional – adds built‑in sources, but they have higher ordinals
                .addDefaultSources()
                // optional – adds any discovered sources
                .addDiscoveredSources()
                .build();

        // 1. The source should be found by name
        Optional<ConfigSource> found = config.getConfigSource(sourceName);
        assertTrue("ConfigSource should be present for existing name", found.isPresent());
        assertSame("Returned ConfigSource should be the same instance that was added", testSource, found.get());

        // 2. A non‑existent name should yield an empty Optional
        Optional<ConfigSource> missing = config.getConfigSource("non‑existent");
        assertFalse("ConfigSource should be absent for unknown name", missing.isPresent());
    }
}
