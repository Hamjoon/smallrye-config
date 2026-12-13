package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_38_STest {

    @Test
    public void testGetLatestPropertyNames() {
        // Config source with lower ordinal
        ConfigSource lowOrdinalSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();
            {
                props.put("foo", "low");
                props.put("bar", "onlyLow");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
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
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Config source with higher ordinal that overrides "foo"
        ConfigSource highOrdinalSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();
            {
                props.put("foo", "high");
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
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
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(lowOrdinalSource, highOrdinalSource)
                .build();

        // Verify that the effective value for "foo" comes from the higher‑ordinal source
        assertEquals("high", config.getValue("foo", String.class));

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> nameSet = StreamSupport.stream(latestNames.spliterator(), false)
                .collect(Collectors.toSet());

        // The set should contain exactly the two distinct property names
        assertThat(nameSet, Matchers.containsInAnyOrder("foo", "bar"));
        assertEquals(2, nameSet.size());
    }
}
