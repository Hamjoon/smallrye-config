package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_22_SBTest {

    @Test
    public void testGetOptionalValue() {
        // Config source that provides indexed properties with a higher ordinal
        ConfigSource indexedSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();
            {
                props.put("my.array[0]", "a");
                props.put("my.array[1]", "b");
            }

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
                return "indexedSource";
            }

            @Override
            public int getOrdinal() {
                return 200; // higher ordinal
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Config source that provides a comma‑separated value with a lower ordinal
        ConfigSource commaSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();
            {
                props.put("my.array", "c,d");
                props.put("my.prop", "hello");
            }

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
                return "commaSource";
            }

            @Override
            public int getOrdinal() {
                return 100; // lower ordinal
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(indexedSource, commaSource)
                .build();

        // 1. Optional value for an existing simple property
        Optional<String> optSimple = config.getOptionalValue("my.prop", String.class);
        assertTrue("Expected optional to be present for my.prop", optSimple.isPresent());
        assertEquals("hello", optSimple.get());

        // 2. Optional value for a missing property should be empty
        Optional<Integer> optMissing = config.getOptionalValue("non.existent", Integer.class);
        assertFalse("Expected optional to be empty for non.existent", optMissing.isPresent());

        // 3. Optional value for an array property – indexed values should win over comma‑separated
        Optional<String[]> optArray = config.getOptionalValue("my.array", String[].class);
        assertTrue("Expected optional array to be present for my.array", optArray.isPresent());
        String[] array = optArray.get();
        assertArrayEquals(new String[] { "a", "b" }, array);
    }
}
