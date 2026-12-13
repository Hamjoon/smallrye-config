package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_35_SUTest {

    // Simple config‑mapping interface used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int age();

        @WithDefault("true")
        boolean enabled();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a minimal ConfigSource with the required properties
        Map<String, String> props = new HashMap<>();
        props.put("my.name", "John");
        props.put("my.age", "30");
        // Note: we deliberately do NOT set "my.enabled" to verify @WithDefault works

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public int getOrdinal() {
                return 100; // high enough to win over defaults
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            // Required for newer MicroProfile Config versions
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build a SmallRyeConfig instance that includes our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .addDiscoveredInterceptors()
                .withSources(testSource)
                .build();

        // Retrieve the config mapping
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping must not be null", mapping);

        // Verify that values are correctly read from the ConfigSource
        assertEquals("John", mapping.name());
        assertEquals(30, mapping.age());

        // Verify that the default value is applied when the property is missing
        assertTrue("Default value for 'enabled' should be true", mapping.enabled());
    }
}
