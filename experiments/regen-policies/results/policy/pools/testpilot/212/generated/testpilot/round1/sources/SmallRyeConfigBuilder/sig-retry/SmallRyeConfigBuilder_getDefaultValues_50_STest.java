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

        // The map returned by getDefaultValues() is mutable. Verify that we can modify it
        // without affecting the builder's internal default values.
        defaults.put("new.prop", "value");
        assertEquals("value", defaults.get("new.prop"));
        assertEquals("Map should now contain three entries", 3, defaults.size());

        // Ensure the builder's own default values have not been polluted by the external modification
        Map<String, String> builderDefaults = builder.getDefaultValues();
        assertFalse("Builder's default values should not contain the externally added entry",
                builderDefaults.containsKey("new.prop"));
        assertEquals("Builder's default values should still contain exactly two entries",
                2, builderDefaults.size());
    }
}
