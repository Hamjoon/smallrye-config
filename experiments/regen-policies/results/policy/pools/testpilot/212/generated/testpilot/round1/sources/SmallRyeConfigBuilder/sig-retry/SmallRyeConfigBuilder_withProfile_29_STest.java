package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfile_29_STest {

    @Test
    public void testWithProfile() {
        // Prepare a config source that contains a default value and a profile‑specific value
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "default");
        props.put("%test.my.prop", "profileValue");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build a SmallRyeConfig with the profile "test"
        ConfigBuilder builder = new SmallRyeConfigBuilder()
                .addConfigSource(source); // ConfigBuilder (MP API) provides this method

        SmallRyeConfig config = ((SmallRyeConfigBuilder) builder)
                .withProfile("test")
                .build();

        // When the profile is active, the profile‑specific value should be returned
        String value = config.getValue("my.prop", String.class);
        assertEquals("profileValue", value);
    }
}
