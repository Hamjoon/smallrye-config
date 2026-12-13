package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedOptionalValues_24_STest {

    @Test
    public void testGetIndexedOptionalValues() {
        // Prepare a simple ConfigSource with indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "10");
        props.put("my.prop[1]", "20");
        props.put("my.prop[2]", "30");

        ConfigSource testSource = new ConfigSource() {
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
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Converter from String to Integer
        Converter<Integer> intConverter = Integer::valueOf;

        // Collection factory for an ArrayList<Integer>
        IntFunction<ArrayList<Integer>> listFactory = ArrayList::new;

        // 1. Verify that indexed values are returned correctly
        Optional<ArrayList<Integer>> optionalValues = config.getIndexedOptionalValues("my.prop", intConverter, listFactory);
        assertTrue("Optional should be present when indexed values exist", optionalValues.isPresent());

        List<Integer> values = optionalValues.get();
        assertEquals("There should be three values", 3, values.size());
        assertEquals(Integer.valueOf(10), values.get(0));
        assertEquals(Integer.valueOf(20), values.get(1));
        assertEquals(Integer.valueOf(30), values.get(2));

        // 2. Verify that a missing indexed property yields an empty Optional
        Optional<ArrayList<Integer>> missing = config.getIndexedOptionalValues("missing.prop", intConverter, listFactory);
        assertFalse("Optional should be empty when no indexed values are present", missing.isPresent());
    }
}
