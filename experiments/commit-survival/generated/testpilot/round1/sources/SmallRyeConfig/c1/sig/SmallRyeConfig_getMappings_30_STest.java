package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_30_STest {

    @ConfigMapping(prefix = "my")
    public interface MyMapping {
        String value();
    }

    @Test
    public void testGetMappings() {
        // Build a SmallRyeConfig with a single config mapping
        SmallRyeConfig config = (SmallRyeConfig) new SmallRyeConfigBuilder()
                .addMapping(MyMapping.class)
                .build();

        // Retrieve the mappings
        Map<Class<?>, Map<String, ?>> mappings = (Map) config.getMappings();

        // Basic sanity checks
        assertNotNull("Mappings map should not be null", mappings);
        assertEquals("There should be exactly one mapping class", 1, mappings.size());
        assertTrue("Mappings should contain MyMapping.class as a key", mappings.containsKey(MyMapping.class));

        // Inspect the inner map for the MyMapping class
        Map<String, ?> inner = mappings.get(MyMapping.class);
        assertNotNull("Inner map for MyMapping should not be null", inner);
        assertEquals("Inner map should contain exactly one entry (the prefix)", 1, inner.size());
        assertTrue("Inner map should contain the prefix 'my'", inner.containsKey("my"));
        assertNotNull("ConfigMappingObject for prefix 'my' should not be null", inner.get("my"));
    }
}
