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

public class SmallRyeConfig_isPropertyPresent_36_STest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a simple ConfigSource with a single property
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop", "someValue");

        ConfigSource source = new ConfigSource() {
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
                // Default ordinal for user‑provided sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // The property we added should be reported as present
        assertTrue("Property 'my.prop' should be present", config.isPropertyPresent("my.prop"));

        // A property that does not exist should be reported as absent
        assertFalse("Property 'missing.prop' should not be present", config.isPropertyPresent("missing.prop"));
    }
}
