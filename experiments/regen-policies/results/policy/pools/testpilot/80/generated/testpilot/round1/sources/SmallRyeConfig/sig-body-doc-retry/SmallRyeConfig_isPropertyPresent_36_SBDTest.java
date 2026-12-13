package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_36_SBDTest {

    @Test
    public void testIsPropertyPresent() {
        // Create a simple in‑memory ConfigSource with three entries:
        //  - "my.prop"   -> "value"   (non‑empty, should be present)
        //  - "empty.prop"-> ""        (empty, should be considered not present)
        //  - no entry for "missing.prop" (absent)
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props;

            {
                Map<String, String> map = new HashMap<>();
                map.put("my.prop", "value");
                map.put("empty.prop", "");
                props = Collections.unmodifiableMap(map);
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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the test source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Positive case: property exists and has a non‑empty value.
        assertTrue("Property 'my.prop' should be reported as present", config.isPropertyPresent("my.prop"));

        // Empty‑string case: property exists but value is empty → not present.
        assertFalse("Property 'empty.prop' should be reported as not present (empty value)", config.isPropertyPresent("empty.prop"));

        // Missing case: property does not exist at all.
        assertFalse("Property 'missing.prop' should be reported as not present (absent)", config.isPropertyPresent("missing.prop"));
    }
}
