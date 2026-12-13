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

        // 3. The returned map must be unmodifiable – attempts to change it should fail
        try {
            defaults.put("illegal", "value");
            fail("Returned default values map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 4. Adding another default after the map was obtained should be reflected in a fresh call
        builder.withDefaultValue("my.prop.three", "three");
        Map<String, String> refreshed = builder.getDefaultValues();
        assertEquals("Map should now contain three entries", 3, refreshed.size());
        assertEquals("three", refreshed.get("my.prop.three"));
    }
}
