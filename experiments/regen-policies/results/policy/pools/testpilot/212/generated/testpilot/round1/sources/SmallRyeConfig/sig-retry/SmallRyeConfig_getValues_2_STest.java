package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_2_STest {

    @Test
    public void testGetValues() {
        // First config source – lower ordinal
        ConfigSource lowOrdinalSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "1");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "lowOrdinalSource";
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

        // Second config source – higher ordinal, same property name but different value
        ConfigSource highOrdinalSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "2");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "highOrdinalSource";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with both sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(lowOrdinalSource, highOrdinalSource)
                .build();

        // Retrieve all values for the property as Integers
        List<Integer> values = config.getValues("my.prop", Integer.class);

        // Verify that both values are present and ordered by descending ordinal
        assertNotNull("Returned list must not be null", values);
        assertEquals("Exactly two values should be returned", 2, values.size());
        assertEquals("First value should come from the higher‑ordinal source", Integer.valueOf(2), values.get(0));
        assertEquals("Second value should come from the lower‑ordinal source", Integer.valueOf(1), values.get(1));
    }
}
