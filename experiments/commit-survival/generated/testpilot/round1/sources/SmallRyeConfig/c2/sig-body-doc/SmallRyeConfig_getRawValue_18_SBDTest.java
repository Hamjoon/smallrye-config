package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_18_SBDTest {

    /**
     * A minimal {@link ConfigSource} that supplies a single property.
     */
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> props;

        TestConfigSource(Map<String, String> props) {
            this.props = Collections.unmodifiableMap(new HashMap<>(props));
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return "TestConfigSource";
        }

        @Override
        public int getOrdinal() {
            // Low ordinal to avoid interfering with default sources
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }
    }

    @Test
    public void testGetRawValue() {
        // Prepare a config source with a known property
        Map<String, String> data = new HashMap<>();
        data.put("app.message", "Hello, World!");
        data.put("app.number", "42");

        ConfigSource source = new TestConfigSource(data);

        // Build a SmallRyeConfig instance that only uses our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Existing property – should return the exact raw string value
        assertEquals("Hello, World!", config.getRawValue("app.message"));
        assertEquals("42", config.getRawValue("app.number"));

        // Non‑existent property – should return null
        assertNull(config.getRawValue("app.missing"));
    }
}
