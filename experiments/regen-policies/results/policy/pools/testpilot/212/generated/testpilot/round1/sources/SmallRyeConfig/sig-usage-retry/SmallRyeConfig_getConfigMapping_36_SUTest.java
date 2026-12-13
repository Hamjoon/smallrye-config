package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_36_SUTest {

    // Simple config‑mapping interface used for the test
    public interface SimpleConfig {
        String greeting();

        int number();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a map‑based config source with the expected properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.greeting", "hello");
        props.put("my.prefix.number", "42");

        // Build a SmallRyeConfig instance that contains the map source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source", props))
                .build();

        // Retrieve the config mapping using an explicit prefix
        SimpleConfig mapping = config.getConfigMapping(SimpleConfig.class, "my.prefix");

        // Verify that the mapping proxy returns the correct values
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.greeting());
        assertEquals(42, mapping.number());
    }
}
