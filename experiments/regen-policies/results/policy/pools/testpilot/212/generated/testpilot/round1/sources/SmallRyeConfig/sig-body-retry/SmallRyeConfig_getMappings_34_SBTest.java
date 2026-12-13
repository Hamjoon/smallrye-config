package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getMappings_34_SBTest {

    @ConfigMapping(prefix = "")
    interface MyConfig {
        // No explicit @ConfigItem needed – the method name is converted to the property name "my.prop"
        String myProp();
    }

    @Test
    public void testGetMappings() {
        // Prepare a simple config source containing the property used by the mapping
        Map<String, String> sourceMap = new HashMap<>();
        sourceMap.put("my.prop", "hello");

        ConfigSource mapConfigSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(sourceMap);
            }

            @Override
            public String getValue(String propertyName) {
                return sourceMap.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapConfigSource)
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
