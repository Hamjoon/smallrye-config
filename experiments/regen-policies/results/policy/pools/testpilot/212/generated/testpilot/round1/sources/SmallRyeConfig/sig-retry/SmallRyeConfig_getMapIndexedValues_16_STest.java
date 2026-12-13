package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converter;          // Fixed import
import io.smallrye.config.Converters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMapIndexedValues_16_STest {

    @Test
    public void testGetMapIndexedValues() {
        // Build a minimal SmallRyeConfig instance (no sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Input map that mimics indexed configuration keys
        Map<String, String> raw = new HashMap<>();
        raw.put("a[0]", "1");
        raw.put("a[1]", "2");
        raw.put("b[0]", "3");

        // Converters: identity for keys (String -> String) and Integer converter for values
        Converter<String> keyConverter = Converters.identity();
        Converter<Integer> valueConverter = Converters.newConverter(Integer.class);

        // Factories for the resulting map and the collections that hold the values
        IntFunction<Map<String, Collection<Integer>>> mapFactory = size -> new LinkedHashMap<>(size);
        IntFunction<Collection<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // Invoke the method under test
        Map<String, Collection<Integer>> result = config.getMapIndexedValues(
                raw,
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory
        );

        // Verify the structure and contents of the resulting map
        assertEquals("Result map should contain exactly 2 keys", 2, result.size());
        assertTrue("Result map should contain key 'a'", result.containsKey("a"));
        assertTrue("Result map should contain key 'b'", result.containsKey("b"));

        Collection<Integer> aValues = result.get("a");
        Collection<Integer> bValues = result.get("b");

        assertEquals("Key 'a' should have 2 values", 2, aValues.size());
        assertEquals("Key 'b' should have 1 value", 1, bValues.size());

        // Verify ordering of values for key 'a'
        assertArrayEquals("Values for key 'a' should be [1, 2]",
                new Integer[]{1, 2},
                aValues.toArray(new Integer[0]));

        // Verify the single value for key 'b'
        assertArrayEquals("Value for key 'b' should be [3]",
                new Integer[]{3},
                bValues.toArray(new Integer[0]));
    }
}
