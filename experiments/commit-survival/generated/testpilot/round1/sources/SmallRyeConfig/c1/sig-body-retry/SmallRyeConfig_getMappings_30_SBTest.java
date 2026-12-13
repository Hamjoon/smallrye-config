package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_30_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyMapping {
        String value();
    }

    @Test
    public void testGetMappings() {
        // Build a SmallRyeConfig – we do not use addMapping() because the version of
        // SmallRyeConfigBuilder available in the test environment does not provide it.
        // Instead we trigger the mapping registration by explicitly requesting the mapping.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // any source is fine – we only need a config instance
                .build();

        // Force the mapping to be loaded; this will register the mapping internally.
        config.getMapping(MyMapping.class);

        // Retrieve the internal mappings structure
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Object>> mappings = (Map<Class<?>, Map<String, Object>>) (Object) config.getMappings();

        // The outer map must contain an entry for the mapping interface class
        assertTrue("Mappings should contain MyMapping class", mappings.containsKey(MyMapping.class));

        // The inner map is keyed by the prefix defined in the @ConfigMapping annotation
        Map<String, Object> inner = mappings.get(MyMapping.class);
        assertNotNull("Inner map for MyMapping must not be null", inner);
        assertTrue("Inner map must contain the prefix 'my'", inner.containsKey("my"));

        // The value stored for the prefix is an internal ConfigMappingObject; we only verify it is non‑null
        Object mappingObject = inner.get("my");
        assertNotNull("ConfigMappingObject for prefix 'my' must not be null", mappingObject);
    }
}
