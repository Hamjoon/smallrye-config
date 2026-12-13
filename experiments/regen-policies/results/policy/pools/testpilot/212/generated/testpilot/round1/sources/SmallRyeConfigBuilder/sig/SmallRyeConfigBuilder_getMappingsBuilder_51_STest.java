package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_51_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetMappingsBuilder() {
        // Create a new builder
        SmallRyeConfigBuilder configBuilder = new SmallRyeConfigBuilder();

        // Obtain the mappings builder – it must not be null
        ConfigMappings.Builder mappingsBuilder = configBuilder.getMappingsBuilder();
        assertNotNull("Mappings builder should not be null", mappingsBuilder);

        // The same builder instance should be returned on subsequent calls
        ConfigMappings.Builder secondCall = configBuilder.getMappingsBuilder();
        assertSame("Subsequent calls should return the same builder instance", mappingsBuilder, secondCall);

        // Add a simple mapping interface and build the ConfigMappings object
        mappingsBuilder.addMapping(MyConfig.class);
        ConfigMappings mappings = mappingsBuilder.build();

        // The resulting ConfigMappings must be non‑null
        assertNotNull("Built ConfigMappings should not be null", mappings);

        // The mapping we added must be present – we can verify this by checking that
        // the mapping class is known to the ConfigMappings instance.
        // ConfigMappings provides a getMappingClass method for this purpose.
        assertTrue("Mapping class should be registered",
                mappings.getMappingClass(MyConfig.class).isPresent());
    }
}
