package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_49_STest {

    @Test
    public void testGetDefaultValues() {
        // 1. Builder with no defaults should return an empty map
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Map<String, String> empty = builder.getDefaultValues();
        assertNotNull("Default values map must not be null", empty);
        assertTrue("Default values map should be empty initially", empty.isEmpty());

        // 2. Add a couple of default values and verify they appear in the map
        builder.withDefaultValue("my.prop.one", "one");
        builder.withDefaultValue("my.prop.two", "two");
        Map<String, String> defaults = builder.getDefaultValues();

        assertEquals("Map should contain exactly two entries", 2, defaults.size());
        assertEquals("one", defaults.get("my.prop.one"));
        assertEquals("two", defaults.get("my.prop.two"));

        // 3. The returned map is mutable – modifications should be reflected in the same instance
        defaults.put("my.prop.extra", "extra");
        assertEquals("Map should now contain three entries after mutation", 3, defaults.size());
        assertEquals("extra", defaults.get("my.prop.extra"));

        // 4. Adding another default after the map was obtained should be reflected in a fresh call
        builder.withDefaultValue("my.prop.three", "three");
        Map<String, String> refreshed = builder.getDefaultValues();
        assertEquals("Map should now contain three entries from the builder", 3, refreshed.size());
        assertEquals("three", refreshed.get("my.prop.three"));
        // The manually added entry should not be present in the fresh map because the builder
        // maintains its own internal collection.
        assertNull("Manually added entry should not appear in a fresh map", refreshed.get("my.prop.extra"));
    }
}
