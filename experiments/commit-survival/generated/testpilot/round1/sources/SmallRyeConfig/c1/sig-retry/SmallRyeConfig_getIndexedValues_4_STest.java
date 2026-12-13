package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class SmallRyeConfig_getIndexedValues_4_STest {

    @Test
    public void testGetIndexedValues() {
        // Prepare a map that mimics indexed configuration properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "10");
        props.put("my.prop[2]", "30");
        props.put("my.prop[1]", "20"); // out‑of‑order on purpose

        // Minimal ConfigSource exposing the map
        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Build the SmallRyeConfig with our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use the Integer converter and an ArrayList factory
        IntFunction<ArrayList<Integer>> factory = ArrayList::new;
        List<Integer> values = config.getIndexedValues("my.prop",
                Converters.newInteger(),
                factory);

        // Verify that the values are returned in index order (0,1,2)
        assertThat(values, contains(10, 20, 30));
        assertEquals(3, values.size());
    }
}
