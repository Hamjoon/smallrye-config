package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.source.MapConfigSource;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_35_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple source with a single property
        Map<String, String> map = new HashMap<>();
        map.put("my.name", "hello");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", map, 100))
                .build();

        // Retrieve the mapping and verify the value is injected correctly
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertNotNull("Config mapping should not be null", myConfig);
        assertEquals("hello", myConfig.name());

        // Subsequent calls should return the same proxy instance
        MyConfig myConfigAgain = config.getConfigMapping(MyConfig.class);
        assertSame("Subsequent calls should return the same instance", myConfig, myConfigAgain);
    }
}
