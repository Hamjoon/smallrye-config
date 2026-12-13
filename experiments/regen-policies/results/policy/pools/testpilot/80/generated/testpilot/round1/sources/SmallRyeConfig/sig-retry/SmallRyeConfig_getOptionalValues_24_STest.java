package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_24_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource with a comma‑separated list property
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "1,2,3");
        ConfigSource testSource = new ConfigSource() {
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
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // current API uses withSources(...)
                .build();

        // 1. Property is present – expect an Optional containing a List<Integer>
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);
        Optional<List<Integer>> optionalValues = config.getOptionalValues(
                "my.list",
                Integer.class,          // use the overload that accepts a Class<T>
                listFactory);

        assertTrue("Optional should be present for existing property", optionalValues.isPresent());
        List<Integer> expected = Arrays.asList(1, 2, 3);
        assertEquals("Converted list does not match expected values", expected, optionalValues.get());

        // 2. Property is absent – expect an empty Optional
        Optional<List<Integer>> missing = config.getOptionalValues(
                "non.existent",
                Integer.class,
                listFactory);

        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
