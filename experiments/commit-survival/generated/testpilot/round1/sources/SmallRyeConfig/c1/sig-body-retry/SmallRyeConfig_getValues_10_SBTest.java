package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a ConfigSource that contains map‑style properties.
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // map key "one" -> three integer values
        props.put("my.map[one]", "1,2,3");
        // map key "two" -> two integer values
        props.put("my.map[two]", "4,5");
        // an unrelated property to ensure it is ignored
        props.put("my.map[ignore].unused", "999");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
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

        // -----------------------------------------------------------------
        // 2. Build the SmallRyeConfig instance with the test source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 3. Invoke getValues with a List factory and verify the result.
        // -----------------------------------------------------------------
        IntFunction<ArrayList<Integer>> listFactory = size -> new ArrayList<>(size);
        Map<String, ArrayList<Integer>> result = config.getValues("my.map", String.class, Integer.class, listFactory);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two keys", 2, result.size());
        assertTrue("Map must contain key 'one'", result.containsKey("one"));
        assertTrue("Map must contain key 'two'", result.containsKey("two"));

        // Verify the collections contain the expected values in order.
        assertEquals("Values for key 'one' are incorrect",
                java.util.Arrays.asList(1, 2, 3), result.get("one"));
        assertEquals("Values for key 'two' are incorrect",
                java.util.Arrays.asList(4, 5), result.get("two"));

        // -----------------------------------------------------------------
        // 4. Invoke getValues with a Set factory to ensure the collectionFactory
        //    is honoured (duplicates would be removed, order is not guaranteed).
        // -----------------------------------------------------------------
        IntFunction<Set<Integer>> setFactory = size -> new java.util.LinkedHashSet<>(size);
        Map<String, Set<Integer>> setResult = config.getValues("my.map", String.class, Integer.class, setFactory);

        assertNotNull(setResult);
        assertEquals(2, setResult.size());
        assertTrue(setResult.get("one") instanceof java.util.LinkedHashSet);
        assertEquals(java.util.Collections.unmodifiableSet(java.util.Set.of(1, 2, 3)), setResult.get("one"));
        assertEquals(java.util.Collections.unmodifiableSet(java.util.Set.of(4, 5)), setResult.get("two"));
    }
}
