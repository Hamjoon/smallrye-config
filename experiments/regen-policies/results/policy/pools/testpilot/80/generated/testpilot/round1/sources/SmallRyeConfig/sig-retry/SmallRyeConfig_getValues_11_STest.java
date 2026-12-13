package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_11_STest {

    @Test
    public void testGetValues() {
        // Prepare a map that mimics configuration properties for a map of collections.
        // The SmallRye Config syntax for a map of collections is:
        //   <prefix>.<key>[<index>]=<value>
        Map<String, String> props = new HashMap<>();
        props.put("my.map.foo[0]", "a");
        props.put("my.map.foo[1]", "b");
        props.put("my.map.bar[0]", "c");

        // Build a SmallRyeConfig that only contains the above properties.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(props, "test-source"))
                .build();

        // Use getValues to retrieve a Map<String, Collection<String>>.
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        Map<String, Collection<String>> result = config.getValues("my.map", String.class, String.class, factory);

        // Verify the map contains the expected keys.
        assertEquals("Map should contain exactly 2 keys", 2, result.size());
        assertTrue("Map should contain key 'foo'", result.containsKey("foo"));
        assertTrue("Map should contain key 'bar'", result.containsKey("bar"));

        // Verify the collections for each key.
        Collection<String> fooValues = result.get("foo");
        assertEquals("Key 'foo' should have 2 values", 2, fooValues.size());
        // The order of values is defined by the index in the property name.
        assertEquals("First value for 'foo' should be 'a'", "a", ((ArrayList<String>) fooValues).get(0));
        assertEquals("Second value for 'foo' should be 'b'", "b", ((ArrayList<String>) fooValues).get(1));

        Collection<String> barValues = result.get("bar");
        assertEquals("Key 'bar' should have 1 value", 1, barValues.size());
        assertEquals("Value for 'bar' should be 'c'", "c", ((ArrayList<String>) barValues).get(0));
    }
}
