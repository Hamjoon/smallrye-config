package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Tests for {@link SmallRyeConfig#isPropertyPresent(String)}.
 */
public class SmallRyeConfig_isPropertyPresent_35_STest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a simple property map
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "value");
        props.put("another.prop", "123");

        // Convert the Map to a java.util.Properties instance because SmallRyeConfigBuilder
        // expects a Properties object (the addProperties(Map) overload does not exist).
        Properties properties = new Properties();
        properties.putAll(props);

        // Build a SmallRyeConfig instance that only uses the supplied properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // include default sources (optional, they won't interfere)
                .addDiscoveredSources()       // include discovered sources (optional)
                .addProperties(properties)    // our explicit test properties
                .build();

        // Positive cases – the properties we added should be reported as present
        assertTrue("Property 'my.prop' should be present", config.isPropertyPresent("my.prop"));
        assertTrue("Property 'another.prop' should be present", config.isPropertyPresent("another.prop"));

        // Negative case – a property that was never defined must be reported as absent
        assertFalse("Property 'missing.prop' should NOT be present", config.isPropertyPresent("missing.prop"));

        // Edge case – null or empty string should be treated as not present (no NPE)
        assertFalse("Null property name should NOT be present", config.isPropertyPresent(null));
        assertFalse("Empty property name should NOT be present", config.isPropertyPresent(""));
    }
}
