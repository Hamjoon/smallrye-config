package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_31_SBTest {

    @Test
    public void testGetOptionalValues() {
        // ------------------------------------------------------------
        // 1. Prepare a ConfigSource that contains a map‑of‑collections style
        //    configuration:
        //      my.map.a[0]=10
        //      my.map.a[1]=20
        //      my.map.b[0]=30
        // ------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.a[0]", "10");
        raw.put("my.map.a[1]", "20");
        raw.put("my.map.b[0]", "30");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String propertyName) {
                return raw.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // ------------------------------------------------------------
        // 2. Build the SmallRyeConfig instance using the source above.
        // ------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ------------------------------------------------------------
        // 3. Invoke getOptionalValues for the prefix "my.map".
        //    Keys are Strings, values are Integers, collections are Lists.
        // ------------------------------------------------------------
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues(
                "my.map",
                String.class,
                Integer.class,
                (IntFunction<List<Integer>>) ArrayList::new);

        // ------------------------------------------------------------
        // 4. Verify that the Optional is present and the map contains the
        //    expected entries.
        // ------------------------------------------------------------
        assertTrue("Optional should be present", opt.isPresent());

        Map<String, List<Integer>> result = opt.get();

        // Expected two keys: "a" and "b"
        assertEquals("Map should contain exactly 2 keys", 2, result.size());

        // Verify values for key "a"
        List<Integer> aValues = result.get("a");
        assertNotNull("Values for key 'a' must not be null", aValues);
        assertEquals("Key 'a' should have 2 elements", 2, aValues.size());
        assertEquals(Integer.valueOf(10), aValues.get(0));
        assertEquals(Integer.valueOf(20), aValues.get(1));

        // Verify values for key "b"
        List<Integer> bValues = result.get("b");
        assertNotNull("Values for key 'b' must not be null", bValues);
        assertEquals("Key 'b' should have 1 element", 1, bValues.size());
        assertEquals(Integer.valueOf(30), bValues.get(0));

        // ------------------------------------------------------------
        // 5. Also verify that a non‑existent prefix yields Optional.empty().
        // ------------------------------------------------------------
        Optional<Map<String, List<Integer>>> missing = config.getOptionalValues(
                "non.existent",
                String.class,
                Integer.class,
                (IntFunction<List<Integer>>) ArrayList::new);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
