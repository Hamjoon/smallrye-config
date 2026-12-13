package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_30_STest {

    @ConfigMapping(prefix = "my")
    public static interface MyConfig {
        String name();
    }

    @Test
    public void testGetMappings() {
        // Build a SmallRyeConfig that registers a simple config mapping
        // and provides the required property so that validation succeeds.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withMapping(MyConfig.class)
                // supply the required property for the mapping
                .withDefaultValue("my.name", "test")
                .build();

        // Retrieve the mappings; use raw types to avoid dealing with the internal ConfigMappingObject type
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Object>> mappings = (Map) config.getMappings();

        // Basic sanity checks
        assertNotNull("Mappings map should not be null", mappings);
        assertTrue("Mappings should contain the MyConfig class", mappings.containsKey(MyConfig.class));

        Map<String, Object> innerMap = mappings.get(MyConfig.class);
        assertNotNull("Inner map for MyConfig should not be null", innerMap);
        assertTrue("Inner map should contain the prefix 'my'", innerMap.containsKey("my"));
        assertNotNull("ConfigMappingObject for prefix 'my' should not be null", innerMap.get("my"));
    }
}
