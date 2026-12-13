package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class SmallRyeConfig_isPropertyPresent_36_SBTest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a map with a normal value and an empty value
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "someValue");
        props.put("empty.prop", ""); // empty string should be treated as not present

        // Create a simple ConfigSource that returns the above map
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it overrides defaults
                return 500;
            }
        };

        // Build the SmallRyeConfig with our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Property that exists and has a non‑empty value
        assertTrue("Property 'my.prop' should be reported as present", config.isPropertyPresent("my.prop"));

        // Property that exists but is empty – should be reported as not present
        assertFalse("Property 'empty.prop' should be reported as not present because its value is empty",
                config.isPropertyPresent("empty.prop"));

        // Property that does not exist at all
        assertFalse("Non‑existent property should be reported as not present", config.isPropertyPresent("missing.prop"));
    }
}
