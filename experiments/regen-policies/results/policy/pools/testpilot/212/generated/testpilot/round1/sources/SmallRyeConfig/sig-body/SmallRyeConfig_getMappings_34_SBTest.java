package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigItem;
import io.smallrye.config.source.MapConfigSource;
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getMappings_34_SBTest {

    @ConfigMapping(prefix = "")
    interface MyConfig {
        @ConfigItem(name = "my.prop")
        String myProp();
    }

    @Test
    public void testGetMappings() {
        // Prepare a simple config source containing the property used by the mapping
        Map<String, String> sourceMap = new HashMap<>();
        sourceMap.put("my.prop", "hello");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source", sourceMap, 100))
                .withMapping(MyConfig.class)
                .build();

        // Retrieve the mappings map
        Map<Class<?>, Map<String, Object>> mappings = config.getMappings();

        // Verify that the mapping class is present
        assertThat(mappings, Matchers.hasKey(MyConfig.class));

        // Verify the inner map contains the expected property/value pair
        Map<String, Object> inner = mappings.get(MyConfig.class);
        assertNotNull("Inner mapping map should not be null", inner);
        assertEquals("The inner map should contain exactly one entry", 1, inner.size());
        assertEquals("hello", inner.get("my.prop"));
    }
}
