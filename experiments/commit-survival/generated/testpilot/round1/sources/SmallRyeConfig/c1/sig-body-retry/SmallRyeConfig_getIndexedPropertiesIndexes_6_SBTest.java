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
public class SmallRyeConfig_getIndexedPropertiesIndexes_6_SBTest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a set of property names with various indexed forms
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].value", "zero");
        props.put("my.prop[1].value", "one");
        props.put("my.prop[2].value", "two");
        props.put("my.prop[10].value", "ten");
        // Non‑numeric index – should be ignored
        props.put("my.prop[abc].value", "ignore");
        // Ends with a dot – should be ignored
        props.put("my.prop[3].", "ignore");
        // No closing bracket – should be ignored
        props.put("my.prop[4value", "ignore");

        ConfigSource testSource = new ConfigSource() {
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
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");

        // Expected numeric indexes in sorted order: 0, 1, 2, 10
        assertThat(indexes, Matchers.contains(0, 1, 2, 10));
        assertEquals(4, indexes.size());
    }
}
