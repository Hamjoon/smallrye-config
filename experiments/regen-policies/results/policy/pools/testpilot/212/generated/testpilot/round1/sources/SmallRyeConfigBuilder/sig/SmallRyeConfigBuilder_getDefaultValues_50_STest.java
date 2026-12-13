package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_50_STest {

    @Test
    public void testGetDefaultValues() {
        // Create a builder and register a couple of default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "123")
                .withDefaultValue("another.prop", "abc");

        // Retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Verify that the map contains exactly the entries we added
        assertEquals("Map should contain exactly two entries", 2, defaults.size());
        assertEquals("123", defaults.get("my.prop"));
        assertEquals("abc", defaults.get("another.prop"));

        // The map returned by getDefaultValues() should be immutable – attempts to modify it must fail
        try {
            defaults.put("new.prop", "value");
            fail("Expected UnsupportedOperationException when modifying the default values map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
