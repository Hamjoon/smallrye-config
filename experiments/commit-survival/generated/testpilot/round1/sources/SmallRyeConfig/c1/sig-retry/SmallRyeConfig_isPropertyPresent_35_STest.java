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

public class SmallRyeConfig_isPropertyPresent_35_STest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a simple ConfigSource containing a single property
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "someValue");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Property that exists in the custom source
        assertTrue("Property 'my.prop' should be reported as present",
                config.isPropertyPresent("my.prop"));

        // Property that does NOT exist
        assertFalse("Property 'missing.prop' should be reported as absent",
                config.isPropertyPresent("missing.prop"));
    }
}
