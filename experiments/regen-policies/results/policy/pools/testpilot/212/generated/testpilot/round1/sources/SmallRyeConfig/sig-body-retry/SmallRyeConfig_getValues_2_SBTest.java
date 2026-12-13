package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getValues_2_SBTest {

    @Test
    public void testGetValues() {
        // First config source – lower ordinal
        ConfigSource source1 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "10");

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
                return "source1";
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

        // Second config source – higher ordinal, same key with a different value
        ConfigSource source2 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "20");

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
                return "source2";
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

        // Build the SmallRyeConfig with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source1)
                .addConfigSource(source2)
                .build();

        // 1. Verify that getValues returns both values (order is based on source priority)
        List<Integer> values = config.getValues("my.prop", Integer.class);
        assertThat("Expected two values from both config sources", values, hasSize(2));
        // The higher‑ordinal source should appear first
        assertThat(values, contains(20, 10));

        // 2. Verify conversion works for a different type (String)
        List<String> stringValues = config.getValues("my.prop", String.class);
        assertThat(stringValues, contains("20", "10"));

        // 3. Verify that a missing property yields an empty list
        List<String> missing = config.getValues("non.existent", String.class);
        assertThat(missing, is(empty()));
    }
}
