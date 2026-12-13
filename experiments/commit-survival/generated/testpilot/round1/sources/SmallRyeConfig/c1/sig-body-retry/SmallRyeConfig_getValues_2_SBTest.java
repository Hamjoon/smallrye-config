package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_2_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource that returns a comma‑separated list
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.list", "10, 20,30");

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with only our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .addDefaultInterceptors()
                .build();

        // 1. Verify that an ArrayList is returned with the correctly converted Integer values
        IntFunction<ArrayList<Integer>> arrayListFactory = ArrayList::new;
        ArrayList<Integer> list = config.getValues("my.list", Integer.class, arrayListFactory);
        assertNotNull("Returned collection must not be null", list);
        assertEquals("Expected three elements", 3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));

        // 2. Verify that a different collection type (LinkedHashSet) works as well
        IntFunction<LinkedHashSet<Integer>> setFactory = LinkedHashSet::new;
        LinkedHashSet<Integer> set = config.getValues("my.list", Integer.class, setFactory);
        assertNotNull("Returned collection must not be null", set);
        assertEquals("Expected three distinct elements", 3, set.size());
        // LinkedHashSet preserves insertion order, so we can check the order as well
        Integer[] expected = {10, 20, 30};
        assertArrayEquals("Elements must be in the same order as the source string", expected, set.toArray());

        // 3. Verify that a missing property yields an empty collection (not null)
        ArrayList<Integer> empty = config.getValues("non.existent", Integer.class, arrayListFactory);
        assertNotNull("Empty collection must not be null", empty);
        assertTrue("Collection for missing property should be empty", empty.isEmpty());
    }
}
