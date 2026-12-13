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

public class SmallRyeConfig_isPropertyPresent_35_SDTest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a simple ConfigSource with a few properties
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "someValue");
        data.put("empty.prop", ""); // present but empty

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // low ordinal to make sure it is considered
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig instance with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the current API to add a source
                .build();

        // Existing property with a non‑empty value
        assertTrue("Property 'my.prop' should be reported as present",
                config.isPropertyPresent("my.prop"));

        // Existing property with an empty value – still considered present
        assertTrue("Property 'empty.prop' should be reported as present even if its value is empty",
                config.isPropertyPresent("empty.prop"));

        // Completely missing property
        assertFalse("Property 'missing.prop' should be reported as not present",
                config.isPropertyPresent("missing.prop"));
    }
}
