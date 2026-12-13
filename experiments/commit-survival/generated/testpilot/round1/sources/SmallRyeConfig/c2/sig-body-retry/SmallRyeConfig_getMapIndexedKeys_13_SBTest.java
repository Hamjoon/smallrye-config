package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getMapIndexedKeys(String)}.
 */
public class SmallRyeConfig_getMapIndexedKeys_13_SBTest {

    @Test
    public void testGetMapIndexedKeys() {
        // -----------------------------------------------------------------
        // Prepare a SmallRyeConfig instance with a few properties
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.prop.key1", "value1");
        props.put("my.prop.key2", "value2");
        props.put("other.prop.key", "other");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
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

                    @Override
                    public Set<String> getPropertyNames() {
                        return props.keySet();
                    }
                })
                .build();

        // -----------------------------------------------------------------
        // 1. Test with a non‑empty prefix
        // -----------------------------------------------------------------
        Map<String, String> indexed = config.getMapIndexedKeys("my.prop");
        assertEquals("Expected exactly two indexed entries for prefix 'my.prop'", 2, indexed.size());
        assertTrue("Missing key 'key1'", indexed.containsKey("key1"));
        assertTrue("Missing key 'key2'", indexed.containsKey("key2"));
        assertEquals("my.prop.key1", indexed.get("key1"));
        assertEquals("my.prop.key2", indexed.get("key2"));

        // -----------------------------------------------------------------
        // 2. Test with an empty prefix – should return every property name
        // -----------------------------------------------------------------
        Map<String, String> all = config.getMapIndexedKeys("");
        assertEquals("Expected three entries for empty prefix", 3, all.size());
        assertEquals("my.prop.key1", all.get("my.prop.key1"));
        assertEquals("my.prop.key2", all.get("my.prop.key2"));
        assertEquals("other.prop.key", all.get("other.prop.key"));
    }
}
