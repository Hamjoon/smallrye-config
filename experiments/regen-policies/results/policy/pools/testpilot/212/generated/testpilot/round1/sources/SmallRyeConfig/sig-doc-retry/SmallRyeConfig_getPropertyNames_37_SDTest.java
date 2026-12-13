package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_37_SDTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple config source with two distinct keys
        Map<String, String> data = new HashMap<>();
        data.put("my.prop1", "value1");
        data.put("my.prop2", "value2");

        // Build a SmallRyeConfig that only contains the above source.
        // We avoid adding the default/discovered sources so the test is deterministic.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MapConfigSource(data, "test-source"))
                .build();

        // Retrieve the property names
        Iterable<String> propertyNames = config.getPropertyNames();

        // Verify that both keys are present
        assertThat(propertyNames, Matchers.hasItem("my.prop1"));
        assertThat(propertyNames, Matchers.hasItem("my.prop2"));

        // Additionally, ensure that at least the two expected keys are reported
        // (the iterable may contain other keys from internal sources, which is fine)
        long count = 0;
        for (String name : propertyNames) {
            if ("my.prop1".equals(name) || "my.prop2".equals(name)) {
                count++;
            }
        }
        assertEquals("Both test properties should be present", 2, count);
    }
}
