package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_4_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource containing a comma‑separated list
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "1,2,3");
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(testSource)
                .build();

        // Converter for Integer values
        var intConverter = Converters.newConverter(Integer.class);

        // Collection factory – creates an ArrayList sized to the expected number of elements
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);

        // 1. Normal case – property exists and contains three comma‑separated values
        List<Integer> values = config.getValues("my.list", intConverter, listFactory);
        assertNotNull("Resulting collection should not be null", values);
        assertEquals("Collection should contain three elements", 3, values.size());
        assertTrue("Collection should contain 1", values.contains(1));
        assertTrue("Collection should contain 2", values.contains(2));
        assertTrue("Collection should contain 3", values.contains(3));

        // 2. Missing property – should return an empty collection (not null)
        List<Integer> missing = config.getValues("non.existent", intConverter, listFactory);
        assertNotNull("Missing property should yield a non‑null collection", missing);
        assertTrue("Missing property should yield an empty collection", missing.isEmpty());
    }
}
