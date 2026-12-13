package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_22_STest {

    @Test
    public void testGetOptionalValues() {
        // Create a simple ConfigSource that provides a comma‑separated list
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Map.of("my.list", "a,b,c");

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
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Factory for a mutable List with the expected size
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);

        // 1. Property exists – should return a populated Optional
        Optional<List<String>> present = config.getOptionalValues("my.list", String.class, listFactory);
        assertTrue("Optional should be present for existing key", present.isPresent());
        List<String> values = present.get();
        assertThat(values, contains("a", "b", "c"));
        assertEquals("List size should match number of items", 3, values.size());

        // 2. Property does not exist – should return an empty Optional
        Optional<List<String>> absent = config.getOptionalValues("missing.key", String.class, listFactory);
        assertFalse("Optional should be empty for missing key", absent.isPresent());
    }
}
