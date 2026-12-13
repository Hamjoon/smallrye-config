package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_21_STest {

    @Test
    public void testGetRawValue() {
        // Simple property – raw value should be returned unchanged
        Map<String, String> simpleMap = Collections.singletonMap("my.prop", "123");
        SmallRyeConfig simpleConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(simpleMap, "simple"))
                .build();

        assertEquals("123", simpleConfig.getRawValue("my.prop"));
        assertNull(simpleConfig.getRawValue("non.existent"));

        // Property with interpolation – raw value should contain the placeholder,
        // not the interpolated result
        Map<String, String> interpolatedMap = Map.of(
                "greeting", "Hello ${name}",
                "name", "World"
        );
        SmallRyeConfig interpolatedConfig = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(interpolatedMap, "interpolated"))
                .build();

        // Raw value keeps the placeholder
        assertEquals("Hello ${name}", interpolatedConfig.getRawValue("greeting"));
        // The resolved value (via getValue) would be "Hello World", but we are testing getRawValue
        assertEquals("World", interpolatedConfig.getRawValue("name"));
    }
}
