package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeys_28_STest {

    @Test
    public void testWithSecretKeys() {
        // Prepare a simple ConfigSource that contains both a secret and a non‑secret property
        Map<String, String> props = new HashMap<>();
        props.put("my.password", "12345");
        props.put("my.username", "bob");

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
                // High enough ordinal to be considered
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the configuration, declaring "my.password" as a secret key
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withSecretKeys("my.password")
                .build();

        // The secret value must be masked
        String masked = config.getValue("my.password", String.class);
        assertEquals("******", masked);

        // Non‑secret values must be returned unchanged
        String username = config.getValue("my.username", String.class);
        assertEquals("bob", username);
    }
}
