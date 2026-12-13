package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- added import

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_34_STest {

    // Simple ConfigSource that returns a fixed map of properties.
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> props;

        TestConfigSource(Map<String, String> props) {
            this.props = Collections.unmodifiableMap(new HashMap<>(props));
        }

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
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a config source with two distinct properties.
        Map<String, String> sourceProps = new HashMap<>();
        sourceProps.put("my.prop1", "value1");
        sourceProps.put("my.prop2", "value2");

        // Build a SmallRyeConfig that includes the test source.
        SmallRyeConfig config = (SmallRyeConfig) new SmallRyeConfigBuilder()
                .addConfigSource(new TestConfigSource(sourceProps))
                .build();

        // 1. No property has been accessed yet – the iterable should be empty.
        Iterable<String> initial = config.getLatestPropertyNames();
        List<String> initialList = toList(initial);
        assertTrue("Expected no latest property names before any access", initialList.isEmpty());

        // 2. Access a single property.
        String val = config.getValue("my.prop1", String.class);
        assertEquals("value1", val);

        // 3. The latest property names should now contain exactly the accessed key.
        Iterable<String> afterAccess = config.getLatestPropertyNames();
        List<String> afterAccessList = toList(afterAccess);
        assertThat("Latest property names should contain the accessed key",
                afterAccessList, Matchers.hasItem("my.prop1"));
        assertThat("Latest property names should not contain an un‑accessed key",
                afterAccessList, Matchers.not(Matchers.hasItem("my.prop2")));

        // 4. A second call without further accesses should return an empty iterable again.
        Iterable<String> secondCall = config.getLatestPropertyNames();
        List<String> secondCallList = toList(secondCall);
        assertTrue("Expected no latest property names after the previous call has been consumed", secondCallList.isEmpty());
    }

    // Helper to materialise an Iterable into a mutable List.
    private static List<String> toList(Iterable<String> iterable) {
        List<String> list = new ArrayList<>();
        for (String s : iterable) {
            list.add(s);
        }
        return list;
    }
}
