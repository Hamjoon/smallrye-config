package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMapIndexedValues_16_SBTest {

    @Test
    public void testGetMapIndexedValues() {
        // Build a minimal config instance – we only need the instance to call the package‑private method.
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultSources().build();

        /*
         * The `getMapIndexedValues` method expects the source map to contain indexed keys
         * (e.g. "first[0]" → "1", "first[1]" → "2") rather than a comma‑separated list.
         * It will group values that share the same prefix (the part before the '[') and
         * order them according to the numeric index.
         */
        Map<String, String> source = new LinkedHashMap<>();
        source.put("first[0]", "1");
        source.put("first[1]", "2");
        source.put("second[0]", "3");

        // Verify that the mapFactory receives the correct size (2 distinct prefixes).
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> {
            assertEquals("Map factory should receive the number of distinct keys", 2, size);
            return new LinkedHashMap<>();
        };

        // Verify that the collectionFactory receives the correct size for each entry.
        IntFunction<List<Integer>> collectionFactory = size -> {
            // size corresponds to the number of indexed values for the current key.
            // For "first" we expect 2, for "second" we expect 1 – the method under test will call this twice.
            assertTrue("Collection size should be positive", size > 0);
            return new ArrayList<>(size);
        };

        // Call the method under test.
        Map<String, List<Integer>> result = config.getMapIndexedValues(
                source,
                Converters.STRING_CONVERTER,   // key converter (String → String)
                Converters.INTEGER_CONVERTER, // value converter (String → Integer)
                mapFactory,
                collectionFactory);

        // Expected result.
        Map<String, List<Integer>> expected = new LinkedHashMap<>();
        expected.put("first", List.of(1, 2));
        expected.put("second", List.of(3));

        // Assertions on the returned map.
        assertEquals("Result map should contain exactly the expected keys", expected.keySet(), result.keySet());
        assertEquals("Result map should have the expected size", expected.size(), result.size());

        // Verify each entry's collection content.
        expected.forEach((k, v) -> assertEquals("Values for key '" + k + "' do not match", v, result.get(k)));
    }
}
