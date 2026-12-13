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

public class SmallRyeConfig_isPropertyPresent_39_STest {

    @Test
    public void testIsPropertyPresent() {
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("app.name", "demo");
        props.put("app.version", "1.0.0");

        ConfigSource mapSource = new ConfigSource() {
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
                return "map-source";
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

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Existing properties must be reported as present
        assertTrue("Property 'app.name' should be present", config.isPropertyPresent("app.name"));
        assertTrue("Property 'app.version' should be present", config.isPropertyPresent("app.version"));

        // Non‑existent property must be reported as absent
        assertFalse("Property 'app.description' should NOT be present", config.isPropertyPresent("app.description"));
        assertFalse("Null property name should NOT be present", config.isPropertyPresent(null));
    }
}
