package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_34_STest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a simple map‑based config source
        Map<String, String> props = new HashMap<>();
        props.put("my.prop1", "value1");
        props.put("my.prop2", "42");
        props.put("unused.prop", "ignore");

        // Build a SmallRyeConfig that uses the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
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
                })
                .build();

        // Access two properties – these accesses should be recorded
        String v1 = config.getValue("my.prop1", String.class);
        Integer v2 = config.getValue("my.prop2", Integer.class);
        assertEquals("value1", v1);
        assertEquals(Integer.valueOf(42), v2);

        // First call to getLatestPropertyNames should contain the two accessed keys
        List<String> firstCall = new ArrayList<>();
        config.getLatestPropertyNames().forEach(firstCall::add);
        assertThat(firstCall, containsInAnyOrder("my.prop1", "my.prop2"));

        // No further property accesses – a second call should return an empty iterable
        List<String> secondCall = new ArrayList<>();
        config.getLatestPropertyNames().forEach(secondCall::add);
        assertTrue("Expected no new property names after the previous call", secondCall.isEmpty());

        // Access another property and verify it appears in the next call
        String unused = config.getValue("unused.prop", String.class);
        assertEquals("ignore", unused);

        List<String> thirdCall = new ArrayList<>();
        config.getLatestPropertyNames().forEach(thirdCall::add);
        assertThat(thirdCall, contains("unused.prop"));
    }
}
