package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_28_SBTest {

    @Test
    public void testGetOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig with a custom ConfigSource that contains
        //    a map of collections:
        //      my.map.foo[0]=1
        //      my.map.foo[1]=2
        //      my.map.bar[0]=3
        // -----------------------------------------------------------------
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props;

            {
                Map<String, String> m = new HashMap<>();
                m.put("my.map.foo[0]", "1");
                m.put("my.map.foo[1]", "2");
                m.put("my.map.bar[0]", "3");
                props = Collections.unmodifiableMap(m);
            }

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // MicroProfile ConfigSource requires this method
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 2. Invoke getOptionalValues for the prefix "my.map"
        // -----------------------------------------------------------------
        IntFunction<ArrayList<Integer>> collectionFactory = ArrayList::new;
        Optional<Map<String, ArrayList<Integer>>> opt = config.getOptionalValues(
                "my.map",
                String.class,
                Integer.class,
                collectionFactory);

        // -----------------------------------------------------------------
        // 3. Verify the result
        // -----------------------------------------------------------------
        assertTrue("Optional should be present", opt.isPresent());

        Map<String, ArrayList<Integer>> result = opt.get();

        // Expected map size
        assertEquals("Map should contain two keys", 2, result.size());

        // Verify values for key "foo"
        assertTrue("Map should contain key 'foo'", result.containsKey("foo"));
        ArrayList<Integer> fooVals = result.get("foo");
        assertEquals("Key 'foo' should have two elements", 2, fooVals.size());
        assertEquals(Integer.valueOf(1), fooVals.get(0));
        assertEquals(Integer.valueOf(2), fooVals.get(1));

        // Verify values for key "bar"
        assertTrue("Map should contain key 'bar'", result.containsKey("bar"));
        ArrayList<Integer> barVals = result.get("bar");
        assertEquals("Key 'bar' should have one element", 1, barVals.size());
        assertEquals(Integer.valueOf(3), barVals.get(0));

        // -----------------------------------------------------------------
        // 4. Verify that a non‑existent prefix returns Optional.empty()
        // -----------------------------------------------------------------
        Optional<Map<String, ArrayList<Integer>>> missing = config.getOptionalValues(
                "non.existent",
                String.class,
                Integer.class,
                collectionFactory);
        assertFalse("Optional should be empty for a missing prefix", missing.isPresent());
    }
}
