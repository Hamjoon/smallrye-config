package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSecretKeys(String...)}.
 */
public class SmallRyeConfigBuilder_withSecretKeys_28_STest {

    @Test
    public void testWithSecretKeys() {
        // a config source that contains a secret property and a normal property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.secret", "actual-value");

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build a config that knows "my.secret" is a secret key
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withSecretKeys("my.secret")
                .build();

        // The secret key must be masked
        String masked = config.getValue("my.secret", String.class);
        assertEquals("******", masked);

        // A non‑secret key (not present in the source) should behave normally (null)
        assertNull(config.getValue("other.key", String.class));
    }
}
