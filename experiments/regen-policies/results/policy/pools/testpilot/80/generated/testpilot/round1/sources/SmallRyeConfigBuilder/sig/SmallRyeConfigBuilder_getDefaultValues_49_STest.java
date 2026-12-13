package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_49_STest {

    @Test
    public void testGetDefaultValues() {
        // Arrange: create a builder and register a few default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "123")
                .withDefaultValue("another.prop", "abc");

        // Act: retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Assert: the map contains exactly the values we added
        assertEquals("Map should contain exactly two entries", 2, defaults.size());
        assertEquals("123", defaults.get("my.prop"));
        assertEquals("abc", defaults.get("another.prop"));

        // The returned map should be unmodifiable – attempting to modify it must fail
        try {
            defaults.put("new.prop", "value");
            fail("Expected UnsupportedOperationException when modifying the defaults map");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Adding a new default after the map has been obtained must not affect the previously
        // retrieved map (the builder should return a defensive copy)
        builder.withDefaultValue("new.prop", "newValue");
        assertNull("Previously obtained map must not see newly added defaults", defaults.get("new.prop"));
    }
}
