package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, io.smallrye.config.Converter, io.smallrye.config.Converter, IntFunction)}.
 */
public class SmallRyeConfig_getValues_9_SBDTest {

    @Test
    public void testGetValues() {
        // Prepare a configuration source with sub‑properties under "my.map"
        Map<String, String> source = new HashMap<>();
        source.put("my.map.key1", "10");
        source.put("my.map.key2", "20");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source", source, 100))
                .build();

        // Use String keys and Integer values
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters::toString,
                Converters::toInteger,
                mapFactory);

        // Verify the map content
        assertThat(result, Matchers.aMapWithSize(2));
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));
        // Ensure no unexpected keys are present
        assertFalse(result.containsKey("my.map"));
    }
}
