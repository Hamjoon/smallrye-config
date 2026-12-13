package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link SmallRyeConfigBuilder#addDefaultInterceptors()} registers the
 * {@link ProfileConfigSourceInterceptor} which enables profile‑specific property resolution.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_17_SBUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Set the profile that the default interceptor will look for
        System.setProperty("smallrye.config.profile", "dev");
        try {
            // A simple ConfigSource that contains a default value and a profile‑specific value
            final Map<String, String> props = new HashMap<>();
            props.put("my.prop", "default");
            props.put("my.prop%dev", "devValue");

            ConfigSource testSource = new ConfigSource() {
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
                    return "test-source";
                }

                @Override
                public int getOrdinal() {
                    // High enough to win over built‑in sources
                    return 500;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.unmodifiableSet(props.keySet());
                }
            };

            // Build the configuration with default sources *and* default interceptors
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .addDefaultInterceptors()          // <-- method under test
                    .addConfigSources(testSource)      // use var‑args method that exists
                    .build();

            // Because the profile interceptor is active, the profile‑specific value should win
            assertEquals("devValue", config.getValue("my.prop", String.class));
        } finally {
            // Clean up the system property for other tests
            System.clearProperty("smallrye.config.profile");
        }
    }
}
