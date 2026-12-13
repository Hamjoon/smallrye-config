package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_3_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource that contains a comma‑separated list
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "1,2,3");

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

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of keys present in the underlying map
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Capture the size argument passed to the collection factory
        final int[] capturedSize = new int[1];
        IntFunction<List<Integer>> factory = size -> {
            capturedSize[0] = size;
            // Use the size hint to pre‑size the ArrayList
            return new ArrayList<>(size);
        };

        // Invoke getValues
        List<Integer> values = config.getValues("my.list", Integer.class, factory);

        // Verify that the factory received the correct size (3 elements)
        assertEquals("Factory should be called with size 3", 3, capturedSize[0]);

        // Verify the returned collection type and contents
        assertTrue("Returned collection should be an ArrayList", values instanceof ArrayList);
        assertEquals("There should be three values", 3, values.size());
        assertEquals(Integer.valueOf(1), values.get(0));
        assertEquals(Integer.valueOf(2), values.get(1));
        assertEquals(Integer.valueOf(3), values.get(2));
    }
}
