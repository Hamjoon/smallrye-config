package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_STest {

    @Test
    public void testAddDiscoveredInterceptors() {
        // Prepare a simple config source with a default value and a profile‑specific value
        Map<String, String> values = new HashMap<>();
        values.put("my.prop", "default");
        values.put("%test.my.prop", "profileValue");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return values;
            }

            @Override
            public String getValue(String key) {
                return values.get(key);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return values.keySet();
            }
        };

        // Build the configuration, set the profile and add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withProfile("test"); // activate the "test" profile

        // The method under test – it should return the same builder instance
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        assertSame("addDiscoveredInterceptors should return the same builder", builder, returned);

        // Build the config and verify that the profile interceptor is active
        SmallRyeConfig config = builder.build();

        // Because the profile interceptor is expected to be present,
        // the profile‑specific value should win over the default one.
        String resolved = config.getValue("my.prop", String.class);
        assertEquals("profileValue", resolved);
    }
}
