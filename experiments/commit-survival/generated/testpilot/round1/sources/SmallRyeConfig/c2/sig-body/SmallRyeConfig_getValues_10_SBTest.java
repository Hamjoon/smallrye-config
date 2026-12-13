package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.IntFunction;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class, Class, IntFunction)}.
 */
public class SmallRyeConfig_getValues_10_SBTest {

    @Test
    public void testGetValues() {
        // --------------------------------------------------------------------
        // Prepare a config source with map‑of‑collections style properties
        // --------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // String keys, String values
        props.put("my.map.foo[0]", "a");
        props.put("my.map.foo[1]", "b");
        props.put("my.map.bar[0]", "c");
        // Integer keys, String values – to verify key conversion works as well
        props.put("my.map.1[0]", "x");
        props.put("my.map.2[0]", "y");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // --------------------------------------------------------------------
        // Build the SmallRyeConfig instance
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // --------------------------------------------------------------------
        // 1) Retrieve a Map<String, List<String>> and verify its content
        // --------------------------------------------------------------------
        IntFunction<List<String>> listFactory = ArrayList::new;
        Map<String, List<String>> stringMap = config.getValues("my.map", String.class, String.class, listFactory);

        // Expected keys: foo, bar, "1", "2" (the latter are strings because we asked for String keys)
        assertThat(stringMap.keySet(), containsInAnyOrder("foo", "bar", "1", "2"));
        assertThat(stringMap.get("foo"), contains("a", "b"));
        assertThat(stringMap.get("bar"), contains("c"));
        assertThat(stringMap.get("1"), contains("x"));
        assertThat(stringMap.get("2"), contains("y"));

        // --------------------------------------------------------------------
        // 2) Retrieve a Map<Integer, LinkedList<String>> and verify conversion + collection type
        // --------------------------------------------------------------------
        IntFunction<LinkedList<String>> linkedListFactory = LinkedList::new;
        Map<Integer, LinkedList<String>> intMap = config.getValues("my.map", Integer.class, String.class, linkedListFactory);

        // Only the numeric keys should be present when we ask for Integer keys
        assertThat(intMap.keySet(), containsInAnyOrder(1, 2));
        assertThat(intMap.get(1), contains("x"));
        assertThat(intMap.get(2), contains("y"));

        // Verify that the collections are indeed LinkedList instances
        assertTrue(intMap.get(1) instanceof LinkedList);
        assertTrue(intMap.get(2) instanceof LinkedList);
    }
}
