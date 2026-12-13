package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_49_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add a couple of default values using the builder API
        builder.withDefaultValue("my.prop", "123");
        builder.withDefaultValue("another.prop", "abc");

        // Retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Verify that the map is not null and contains the expected entries
        assertNotNull("Default values map should not be null", defaults);
        assertEquals("Map should contain exactly 2 entries", 2, defaults.size());
        assertEquals("Value for 'my.prop' should be '123'", "123", defaults.get("my.prop"));
        assertEquals("Value for 'another.prop' should be 'abc'", "abc", defaults.get("another.prop"));

        // Ensure that the returned map reflects the builder's internal state
        // (modifying the returned map should not affect the builder's internal map)
        defaults.put("new.key", "new.value");
        Map<String, String> defaultsAfterModification = builder.getDefaultValues();
        assertFalse("Builder's internal map should not contain the newly added key",
                defaultsAfterModification.containsKey("new.key"));
    }
}
