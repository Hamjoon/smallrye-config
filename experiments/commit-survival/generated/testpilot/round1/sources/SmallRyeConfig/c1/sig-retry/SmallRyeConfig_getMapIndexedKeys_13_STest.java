package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getMapIndexedKeys_13_STest {

    @Test
    public void testGetMapIndexedKeys() {
        // Prepare a configuration source that contains indexed map entries
        Map<String, String> props = new HashMap<>();
        props.put("my.map[0].key", "firstKey");
        props.put("my.map[0].value", "firstValue");
        props.put("my.map[1].key", "secondKey");
        props.put("my.map[1].value", "secondValue");
        props.put("my.map[2].key", "thirdKey");
        // Note: we deliberately omit a value for index 2 to ensure the method only cares about the key entry

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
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
                    public java.util.Set<String> getPropertyNames() {
                        return props.keySet();
                    }
                })
                .build();

        // Invoke the method under test
        Map<String, String> indexedKeys = config.getMapIndexedKeys("my.map");

        // Verify that all three indexes are present and map to the correct key values
        assertNotNull("Resulting map must not be null", indexedKeys);
        assertEquals("There should be three indexed entries", 3, indexedKeys.size());

        assertEquals("Index 0 should map to firstKey", "firstKey", indexedKeys.get("0"));
        assertEquals("Index 1 should map to secondKey", "secondKey", indexedKeys.get("1"));
        assertEquals("Index 2 should map to thirdKey", "thirdKey", indexedKeys.get("2"));
    }
}
