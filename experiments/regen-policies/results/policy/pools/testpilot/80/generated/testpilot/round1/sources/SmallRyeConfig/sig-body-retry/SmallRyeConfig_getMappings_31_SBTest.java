package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_31_SBTest {

    @ConfigMapping(prefix = "my")
    interface MyMapping {
        String value();
    }

    @Test
    public void testGetMappings() throws Exception {
        // Build a SmallRyeConfig instance that registers the MyMapping config mapping.
        // The SmallRyeConfigBuilder in the version used by the test expects the
        // mapping class together with its prefix.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addMapping(MyMapping.class, "my")
                .build();

        // Retrieve the internal mappings structure.
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();

        // Verify that the outer map contains an entry for the MyMapping class.
        assertTrue("Mappings should contain the MyMapping class", mappings.containsKey(MyMapping.class));

        // Verify the inner map for the MyMapping class.
        Map<String, ConfigMappingObject> inner = mappings.get(MyMapping.class);
        assertNotNull("Inner map for MyMapping should not be null", inner);
        assertEquals("Inner map should contain exactly one entry", 1, inner.size());

        // Verify that the prefix used in the @ConfigMapping annotation is present.
        assertTrue("Inner map should contain the prefix 'my'", inner.containsKey("my"));
        assertNotNull("ConfigMappingObject for prefix 'my' should not be null", inner.get("my"));
    }
}
