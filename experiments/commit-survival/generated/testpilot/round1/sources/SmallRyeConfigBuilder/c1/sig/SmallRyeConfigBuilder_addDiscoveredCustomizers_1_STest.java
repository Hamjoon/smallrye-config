package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredCustomizers()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_STest {

    @Test
    public void testAddDiscoveredCustomizers() {
        // Prepare a simple property set with a profile‑specific variant
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "base");
        props.put("my.prop%dev", "devValue");

        // -----------------------------------------------------------------
        // 1. Build a config without invoking addDiscoveredCustomizers()
        // -----------------------------------------------------------------
        SmallRyeConfig configWithout = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props))
                .build();

        // No profile handling – the base value should be returned
        assertEquals("base", configWithout.getValue("my.prop", String.class));

        // -----------------------------------------------------------------
        // 2. Build a config with addDiscoveredCustomizers() and a profile set
        // -----------------------------------------------------------------
        SmallRyeConfig configWith = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props))
                .addDiscoveredCustomizers()          // <-- method under test
                .setProfile("dev")                    // activate the "dev" profile
                .build();

        // The profile interceptor discovered by addDiscoveredCustomizers()
        // should cause the %dev variant to be selected
        assertEquals("devValue", configWith.getValue("my.prop", String.class));
    }
}
