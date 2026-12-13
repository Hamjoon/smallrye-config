package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedValues_5_STest {

    @Test
    public void testGetIndexedValues() {
        // Prepare a map that mimics a config source with indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "first");
        props.put("my.prop[2]", "third");
        props.put("my.prop[1]", "second");
        // also add a non‑indexed property to ensure it is ignored
        props.put("my.prop", "ignored");

        // Create a simple ConfigSource backed by the map
        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "map-source";
            }

            @Override
            public int getOrdinal() {
                // default ordinal
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Use the getIndexedValues method
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        List<String> indexedValues = config.getIndexedValues("my.prop", Converters.STRING, factory);

        // Verify that the collection contains the values in index order (0,1,2)
        assertEquals("Expected three indexed values", 3, indexedValues.size());
        assertEquals("first", indexedValues.get(0));
        assertEquals("second", indexedValues.get(1));
        assertEquals("third", indexedValues.get(2));

        // Verify that a non‑existent indexed property returns an empty collection
        List<String> empty = config.getIndexedValues("non.existent", Converters.STRING, factory);
        assertTrue("Expected empty collection for unknown key", empty.isEmpty());
    }
}
