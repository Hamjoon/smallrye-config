package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getIndexedPropertiesIndexes(String)}.
 */
public class SmallRyeConfig_getIndexedPropertiesIndexes_7_SBTest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a map with indexed property names
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].value", "first");
        props.put("my.prop[2].value", "second");
        props.put("my.prop[5].value", "third");
        props.put("plain.prop", "plain");

        // Minimal ConfigSource implementation backed by the map above
        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance using only our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Verify that the indexes for the indexed property are returned correctly
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertThat("Indexes for 'my.prop' should contain 0, 2 and 5",
                indexes, Matchers.containsInAnyOrder(0, 2, 5));

        // Verify that a non‑indexed (or non‑existent) property yields an empty list
        List<Integer> empty = config.getIndexedPropertiesIndexes("plain.prop");
        assertTrue("Indexes for a non‑indexed property must be empty", empty.isEmpty());

        List<Integer> alsoEmpty = config.getIndexedPropertiesIndexes("non.existent");
        assertTrue("Indexes for a non‑existent property must be empty", alsoEmpty.isEmpty());
    }
}
