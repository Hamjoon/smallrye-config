package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_STest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // Prepare a ConfigSource that contains two map entries:
        //   my.map[foo] = 1,2,3
        //   my.map[bar] = 4,5
        // -----------------------------------------------------------------
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.map[foo]", "1,2,3");
                props.put("my.map[bar]", "4,5");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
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

            @Override
            public java.util.Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // -----------------------------------------------------------------
        // Build the SmallRyeConfig using the custom source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 1) Verify that the optional map is present and correctly populated.
        // -----------------------------------------------------------------
        IntFunction<ArrayList<Integer>> factory = ArrayList::new;
        Optional<Map<String, ArrayList<Integer>>> opt = config.getOptionalValues(
                "my.map", String.class, Integer.class, factory);

        assertTrue("Optional map should be present", opt.isPresent());

        Map<String, ArrayList<Integer>> map = opt.get();
        assertEquals("Map should contain two keys", 2, map.size());

        // Verify values for key "foo"
        Collection<Integer> fooVals = map.get("foo");
        assertNotNull("Values for key 'foo' must not be null", fooVals);
        assertEquals("Key 'foo' should have three values", 3, fooVals.size());
        assertTrue(fooVals.containsAll(List.of(1, 2, 3)));

        // Verify values for key "bar"
        Collection<Integer> barVals = map.get("bar");
        assertNotNull("Values for key 'bar' must not be null", barVals);
        assertEquals("Key 'bar' should have two values", 2, barVals.size());
        assertTrue(barVals.containsAll(List.of(4, 5)));

        // -----------------------------------------------------------------
        // 2) Verify that a non‑existent prefix yields Optional.empty().
        // -----------------------------------------------------------------
        Optional<Map<String, ArrayList<Integer>>> missing = config.getOptionalValues(
                "non.existent", String.class, Integer.class, factory);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
