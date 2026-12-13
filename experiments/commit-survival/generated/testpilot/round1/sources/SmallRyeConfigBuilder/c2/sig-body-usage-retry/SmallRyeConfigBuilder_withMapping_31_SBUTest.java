package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_SBUTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("default")
        String name();
    }

    @Test
    public void testWithMapping() {
        // Build a config that knows about the MyConfig mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withMapping(MyConfig.class)
                .build();

        // Retrieve the mapping instance from the built config
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping instance should not be null", mapping);

        // Since no external source overrides the property, the default value should be used
        assertEquals("default", mapping.name());

        // Verify that the prefix derived from the mapping class is correctly registered
        // (the config should contain a property key "my.name" even if it only has the default)
        boolean hasDerivedKey = StreamSupport.stream(config.getPropertyNames().spliterator(), false)
                .anyMatch("my.name"::equals);
        assertTrue("Config should contain the derived key", hasDerivedKey);
    }
}
