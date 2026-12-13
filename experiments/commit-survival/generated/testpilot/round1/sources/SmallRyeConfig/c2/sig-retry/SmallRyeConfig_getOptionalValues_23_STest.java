package io.smallrye.config;

import io.smallrye.config.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_23_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with a comma‑separated list property
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "1,2,3");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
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

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Converter for Integer values
        Converter<Integer> intConverter = Integer::valueOf;

        // Collection factory producing an ArrayList
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);

        // 1. Property is present – expect an Optional containing the list [1, 2, 3]
        Optional<ArrayList<Integer>> present = config.getOptionalValues("my.list", intConverter, factory);
        assertTrue("Optional should be present when the property exists", present.isPresent());
        List<Integer> expected = List.of(1, 2, 3);
        assertEquals("The list content should match the comma‑separated values", expected, present.get());

        // 2. Property is absent – expect an empty Optional
        Optional<ArrayList<Integer>> absent = config.getOptionalValues("missing.list", intConverter, factory);
        assertFalse("Optional should be empty when the property does not exist", absent.isPresent());
    }
}
