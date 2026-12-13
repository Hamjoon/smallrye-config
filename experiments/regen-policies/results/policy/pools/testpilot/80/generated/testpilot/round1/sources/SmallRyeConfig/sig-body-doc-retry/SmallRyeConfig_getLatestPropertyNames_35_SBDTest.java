package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;   // corrected package
import org.junit.Test;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class SmallRyeConfig_getLatestPropertyNames_35_SBDTest {

    @Test
    public void testGetLatestPropertyNames() {
        // Prepare a simple map‑based config source
        Map<String, String> values = new HashMap<>();
        values.put("my.prop1", "value1");
        values.put("my.prop2", "value2");

        // Build the SmallRyeConfig with that source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test-source", values, 100))
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Collect them into a Set for easy assertion
        Set<String> nameSet = new HashSet<>();
        latestNames.forEach(nameSet::add);

        // Verify that the iterable contains exactly the keys we supplied
        assertThat(nameSet, containsInAnyOrder("my.prop1", "my.prop2"));
    }
}
