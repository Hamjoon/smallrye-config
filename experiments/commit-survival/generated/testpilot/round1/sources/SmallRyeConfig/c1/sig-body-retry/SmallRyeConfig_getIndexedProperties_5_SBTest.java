package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedProperties_5_SBTest {

    @Test
    public void testGetIndexedProperties() {
        // Prepare a map with a mixture of indexed and non‑indexed property names
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "zero");
        props.put("my.prop[1]", "one");
        props.put("my.prop[10]", "ten");
        props.put("my.prop[2]", "two");
        props.put("my.prop[2].sub", "two-sub");
        // non‑indexed / malformed entries – should be ignored
        props.put("my.prop", "base");
        props.put("my.prop[abc]", "not‑numeric");
        props.put("my.prop[3", "missing‑close");
        props.put("my.prop[4].", "ends‑with‑dot");

        ConfigSource testSource = new ConfigSource() {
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

            // Required by ConfigSource – simply delegate to the map
            @Override
            public String getValue(String key) {
                return props.get(key);
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        List<String> indexed = config.getIndexedProperties("my.prop");

        // Expected list – lexical order as performed by Collections.sort()
        List<String> expected = Arrays.asList(
                "my.prop[0]",
                "my.prop[1]",
                "my.prop[10]",
                "my.prop[2]",
                "my.prop[2].sub"
        );

        assertEquals("Indexed properties should be correctly identified and sorted", expected, indexed);
    }
}
