package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_8_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.1", "one");
        props.put("my.prefix.2", "two");
        props.put("my.prefix.3", "three");
        // unrelated property – should be ignored
        props.put("other.key", "value");

        ConfigSource source = new ConfigSource() {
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

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Keys and values as Strings
        Map<String, String> stringMap = config.getValues("my.prefix", String.class, String.class);
        assertEquals(3, stringMap.size());
        assertEquals("one", stringMap.get("1"));
        assertEquals("two", stringMap.get("2"));
        assertEquals("three", stringMap.get("3"));
        assertFalse(stringMap.containsKey("other.key"));

        // 2. Keys as Integers, values as Strings
        Map<Integer, String> intMap = config.getValues("my.prefix", Integer.class, String.class);
        assertEquals(3, intMap.size());
        assertEquals("one", intMap.get(1));
        assertEquals("two", intMap.get(2));
        assertEquals("three", intMap.get(3));
    }
}
