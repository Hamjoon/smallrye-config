package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getMapValues_14_SBTest {

    @Test
    public void testGetMapValues() {
        // Build a minimal SmallRyeConfig instance (no custom sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Raw map that will be converted: keys and values are strings
        Map<String, String> raw = new LinkedHashMap<>();
        raw.put("10", "true");
        raw.put("20", "false");
        raw.put("30", "true");

        // Converter for the keys: String -> Integer
        Converter<Integer> keyConverter = (String s) -> Integer.valueOf(s);

        // Converter for the values: String -> Boolean
        Converter<Boolean> valueConverter = (String s) -> Boolean.valueOf(s);

        // Map factory that records the expected initial capacity
        IntFunction<Map<Integer, Boolean>> mapFactory = (int size) -> {
            // The size supplied to the factory must match the number of entries in the raw map
            assertEquals("Map factory received unexpected size", raw.size(), size);
            // Use a LinkedHashMap to preserve insertion order for deterministic assertions
            return new LinkedHashMap<>(size);
        };

        // Invoke the method under test
        Map<Integer, Boolean> result = config.getMapValues(raw, keyConverter, valueConverter, mapFactory);

        // Verify the resulting map
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Resulting map must contain exactly three entries", 3, result.size());

        // Expected key/value pairs after conversion
        assertTrue("Result must contain key 10", result.containsKey(10));
        assertTrue("Result must contain key 20", result.containsKey(20));
        assertTrue("Result must contain key 30", result.containsKey(30));

        assertEquals("Value for key 10 is incorrect", Boolean.TRUE, result.get(10));
        assertEquals("Value for key 20 is incorrect", Boolean.FALSE, result.get(20));
        assertEquals("Value for key 30 is incorrect", Boolean.TRUE, result.get(30));

        // Verify that the map preserves insertion order (LinkedHashMap behavior)
        Integer[] expectedOrder = {10, 20, 30};
        int idx = 0;
        for (Integer key : result.keySet()) {
            assertEquals("Insertion order mismatch at position " + idx, expectedOrder[idx], key);
            idx++;
        }
    }
}
