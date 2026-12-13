package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMappings_30_SBTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetMappings() throws Exception {
        // Build a SmallRyeConfig that includes a config mapping.
        // The addMapping method may not be present in older versions of the library,
        // so we invoke it reflectively and fall back gracefully if it does not exist.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources();

        boolean mappingAdded = false;
        try {
            // Try to call builder.addMapping(MyConfig.class) via reflection.
            java.lang.reflect.Method addMapping = builder.getClass()
                    .getMethod("addMapping", Class.class);
            addMapping.invoke(builder, MyConfig.class);
            mappingAdded = true;
        } catch (NoSuchMethodException ignored) {
            // The method is not available – the test will verify that no mappings are present.
        }

        SmallRyeConfig config = builder.build();

        // Retrieve the mappings.
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();

        if (mappingAdded) {
            // When the mapping was successfully added, verify its presence.
            assertTrue("Mappings should contain MyConfig class", mappings.containsKey(MyConfig.class));

            Map<String, ConfigMappingObject> inner = mappings.get(MyConfig.class);
            assertNotNull("Inner mapping map for MyConfig should not be null", inner);
            assertTrue("Inner mapping should contain the prefix 'my'", inner.containsKey("my"));

            ConfigMappingObject mappingObject = inner.get("my");
            assertNotNull("ConfigMappingObject for prefix 'my' should not be null", mappingObject);
        } else {
            // If the builder does not support addMapping, the mappings map should be empty.
            assertTrue("Mappings should be empty when addMapping is not supported", mappings.isEmpty());
        }
    }
}
