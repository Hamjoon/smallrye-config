package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SmallRyeConfig_getIndexedPropertiesIndexes_7_STest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a simple map‑based ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].value", "zero");
        props.put("my.prop[1].value", "one");
        props.put("my.prop[2].value", "two");
        props.put("other.prop", "other");

        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Verify that the indexes for the indexed property are detected correctly
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertThat("Indexes for 'my.prop' should be 0, 1 and 2", indexes,
                Matchers.containsInAnyOrder(0, 1, 2));

        // Verify that a non‑indexed property returns an empty list
        List<Integer> empty = config.getIndexedPropertiesIndexes("nonexistent");
        assertTrue("Indexes for a non‑existent property should be empty", empty.isEmpty());
    }
}
