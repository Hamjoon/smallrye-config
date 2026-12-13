package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedProperties_5_STest {

    @Test
    public void testGetIndexedProperties() {
        // Prepare a map that contains indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "zero");
        props.put("my.prop[1]", "one");
        props.put("my.prop[2]", "two");
        // a non‑indexed property to ensure it is ignored
        props.put("my.prop", "ignored");
        props.put("other.prop", "value");

        // Minimal ConfigSource implementation exposing the map
        ConfigSource testSource = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve indexed properties for the prefix "my.prop"
        List<String> indexed = config.getIndexedProperties("my.prop");

        // Verify that the list contains the values in index order
        assertNotNull("Result should not be null", indexed);
        assertEquals("There should be three indexed values", 3, indexed.size());
        assertEquals("zero", indexed.get(0));
        assertEquals("one", indexed.get(1));
        assertEquals("two", indexed.get(2));

        // Verify that a non‑indexed prefix returns an empty list
        List<String> empty = config.getIndexedProperties("non.existing");
        assertNotNull("Empty result should not be null", empty);
        assertTrue("Result should be empty for unknown prefix", empty.isEmpty());
    }
}
