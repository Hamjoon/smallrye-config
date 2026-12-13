package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class SmallRyeConfig_getConfigMapping_31_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String prop();
    }

    // A class that is NOT a config mapping
    public static class NotMapping {
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple map‑based config source
        Map<String, String> values = new HashMap<>();
        values.put("my.prop", "hello");

        // Build the SmallRyeConfig with the map source and the mapping interface
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", values))
                .withMapping(MyConfig.class)
                .build();

        // Retrieve the mapping and verify the property value
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.prop());

        // Verify that requesting a mapping for a non‑annotated class fails
        try {
            config.getConfigMapping(NotMapping.class);
            fail("Expected IllegalArgumentException for class without @ConfigMapping");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
