package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapPropertySource;   // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class, Class, IntFunction)}.
 */
public class SmallRyeConfig_getValues_11_STest {

    @Test
    public void testGetValues() {
        // Prepare a set of configuration properties that represent a map of collections.
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1[0]", "10");
        props.put("my.map.key1[1]", "20");
        props.put("my.map.key2[0]", "30");

        // Build a SmallRyeConfig instance using the in‑memory MapPropertySource.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapPropertySource("test", props))
                .build();

        // Retrieve the map of collections: Map<String, List<Integer>>
        Map<String, List<Integer>> values = config.getValues(
                "my.map",
                String.class,
                Integer.class,
                (IntFunction<List<Integer>>) ArrayList::new);

        // Verify the map contains the expected keys.
        assertEquals("Map should contain exactly two keys", 2, values.size());
        assertTrue("Map should contain key 'key1'", values.containsKey("key1"));
        assertTrue("Map should contain key 'key2'", values.containsKey("key2"));

        // Verify the collections are correctly populated and ordered.
        List<Integer> key1Values = values.get("key1");
        List<Integer> key2Values = values.get("key2");

        assertThat("Values for key1 should be [10, 20]", key1Values, Matchers.contains(10, 20));
        assertThat("Values for key2 should be [30]", key2Values, Matchers.contains(30));

        // Verify that the concrete collection type is the one supplied by the factory.
        assertTrue("Collection for key1 should be an ArrayList", key1Values instanceof ArrayList);
        assertTrue("Collection for key2 should be an ArrayList", key2Values instanceof ArrayList);
    }
}
