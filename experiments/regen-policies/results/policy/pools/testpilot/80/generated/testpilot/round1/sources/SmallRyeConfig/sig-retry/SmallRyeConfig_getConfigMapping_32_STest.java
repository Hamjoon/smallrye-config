package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;   // <-- use SmallRye's own ConfigMapping annotation
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_STest {

    @ConfigMapping(prefix = "my")
    public static interface MyConfig {
        String prop();
    }

    @Test
    public void testGetConfigMapping() {
        // Build a SmallRyeConfig with a single property that matches the mapping prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addKeyValue("my.prop", "hello")
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // Retrieve the config mapping
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping should not be null", mapping);
        assertEquals("Mapping should return the value from the underlying config source",
                "hello", mapping.prop());
    }
}
