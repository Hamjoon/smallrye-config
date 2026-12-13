package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.inject.WithDefault;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructGroup_2_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("default")
        String prop();
    }

    @Test
    public void testConstructGroup() {
        // Build a SmallRye Config containing the property that the mapping will read
        io.smallrye.config.Config config = new SmallRyeConfigBuilder()
                .withSources(new io.smallrye.config.source.MapConfigSource(
                        java.util.Collections.singletonMap("my.prop", "value"),
                        "test-source",
                        Integer.MAX_VALUE))
                .build();

        // Build the ConfigMappingContext that will be used for constructing the group
        ConfigMappingContext context = ConfigMappingContext.builder()
                .withConfig(config)
                .build();

        // Construct the mapping group
        MyConfig mapping = context.constructGroup(MyConfig.class);

        // Verify that the returned object is not null and implements the interface
        assertNotNull("Mapping object must not be null", mapping);
        assertTrue("Mapping object must implement MyConfig", mapping instanceof MyConfig);

        // Verify that the property value is read from the underlying Config
        assertEquals("value", mapping.prop());
    }
}
