package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructMapping_1_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        @WithDefault("42")
        int count();
    }

    @Test
    public void testConstructMapping() {
        // Build a SmallRyeConfig with the required properties
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.name", "hello")
                .withDefaultValue("my.count", "7");
        Config config = builder.build();

        // Load the mapping context from the config
        ConfigMappingContext context = ConfigMappingLoader.getContext(config);

        // Construct the mapping using the method under test
        MyConfig mapping = context.constructMapping(MyConfig.class, "my");

        // Verify that the mapping reflects the supplied configuration values
        assertEquals("hello", mapping.name());
        assertEquals(7, mapping.count());
    }
}
