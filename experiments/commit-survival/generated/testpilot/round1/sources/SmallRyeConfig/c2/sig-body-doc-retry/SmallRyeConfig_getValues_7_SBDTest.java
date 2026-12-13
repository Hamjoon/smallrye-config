package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_7_SBDTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1️⃣  Build a SmallRyeConfig with a simple Map‑based ConfigSource
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // integer keys → string values
        props.put("my.map.1", "one");
        props.put("my.map.2", "two");
        // string keys → integer values
        props.put("my.map.a", "10");
        props.put("my.map.b", "20");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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
                // high enough to win over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 2️⃣  Verify integer‑key / string‑value conversion
        // -----------------------------------------------------------------
        Map<Integer, String> intKeyMap = config.getValues("my.map", Integer.class, String.class);
        assertEquals("Map size should be 2", 2, intKeyMap.size());
        assertEquals("one", intKeyMap.get(1));
        assertEquals("two", intKeyMap.get(2));

        // -----------------------------------------------------------------
        // 3️⃣  Verify string‑key / integer‑value conversion
        // -----------------------------------------------------------------
        Map<String, Integer> strKeyMap = config.getValues("my.map", String.class, Integer.class);
        assertEquals("Map size should be 2", 2, strKeyMap.size());
        assertEquals(Integer.valueOf(10), strKeyMap.get("a"));
        assertEquals(Integer.valueOf(20), strKeyMap.get("b"));

        // -----------------------------------------------------------------
        // 4️⃣  Verify that a missing prefix throws NoSuchElementException
        // -----------------------------------------------------------------
        try {
            config.getValues("non.existent", String.class, String.class);
            fail("Expected NoSuchElementException for a missing property prefix");
        } catch (NoSuchElementException expected) {
            // expected – nothing to do
        }
    }
}
