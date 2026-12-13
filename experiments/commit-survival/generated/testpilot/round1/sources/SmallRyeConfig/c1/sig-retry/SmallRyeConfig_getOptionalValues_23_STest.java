package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Converter, IntFunction)}.
 */
public class SmallRyeConfig_getOptionalValues_23_STest {

    @Test
    public void testGetOptionalValues() {
        // Create a simple ConfigSource that provides a comma‑separated list for "my.prop"
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "10,20,30");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(testSource)
                .build();

        // Converter for Integer values
        SmallRyeConfig.Converter<Integer> intConverter = Converters.newConverter(Integer.class);

        // Collection factory that creates an ArrayList with the expected size
        IntFunction<ArrayList<Integer>> arrayListFactory = size -> new ArrayList<>(size);

        // 1️⃣ Property is present – we expect an Optional containing the parsed collection
        Optional<ArrayList<Integer>> present = config.getOptionalValues("my.prop", intConverter, arrayListFactory);
        assertTrue("Optional should be present for existing property", present.isPresent());
        ArrayList<Integer> values = present.get();
        assertEquals("Collection size should match number of CSV entries", 3, values.size());
        assertThat("Parsed values should be in the original order", values, Matchers.contains(10, 20, 30));

        // 2️⃣ Property is missing – we expect an empty Optional
        Optional<ArrayList<Integer>> missing = config.getOptionalValues("non.existent", intConverter, arrayListFactory);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
