package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_STest {

    @Test
    public void testGetValues() {
        // Prepare a ConfigSource with map‑style properties
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                // two values for key "foo"
                props.put("test.map.foo[0]", "1");
                props.put("test.map.foo[1]", "2");
                // one value for key "bar"
                props.put("test.map.bar[0]", "3");
                // an unrelated property – should be ignored
                props.put("other.prop", "ignore");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the ConfigSource interface in recent versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the current builder API
                .build();

        // Use a LinkedList factory to verify the collection type is respected.
        // The IntFunction receives the expected size, but LinkedList has no size‑based constructor,
        // so we simply ignore the argument.
        IntFunction<LinkedList<Integer>> factory = i -> new LinkedList<>();

        Map<String, LinkedList<Integer>> result = config.getValues("test.map", String.class, Integer.class, factory);

        // Verify the map contains exactly the expected keys
        assertEquals(2, result.size());
        assertTrue(result.containsKey("foo"));
        assertTrue(result.containsKey("bar"));

        // Verify the collections are of the requested type and contain the correct values
        LinkedList<Integer> fooValues = result.get("foo");
        LinkedList<Integer> barValues = result.get("bar");

        assertTrue(fooValues instanceof LinkedList);
        assertTrue(barValues instanceof LinkedList);

        // Order must be preserved as defined by the index in the property name
        List<Integer> expectedFoo = new ArrayList<>();
        expectedFoo.add(1);
        expectedFoo.add(2);
        assertEquals(expectedFoo, fooValues);

        List<Integer> expectedBar = new ArrayList<>();
        expectedBar.add(3);
        assertEquals(expectedBar, barValues);
    }
}
