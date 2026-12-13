package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_32_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        // No need for @ConfigItem when the method name matches the property name
        String value();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple property source with the expected key/value
        Map<String, String> map = new HashMap<>();
        map.put("my.value", "hello");

        // Build the configuration, registering the mapping and the source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(map, 100))
                .withMapping(MyConfig.class, "my")
                .build();

        // Retrieve the mapped configuration interface
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertNotNull("The mapped configuration should not be null", myConfig);
        assertEquals("The value should be read from the supplied property source", "hello", myConfig.value());
    }
}
