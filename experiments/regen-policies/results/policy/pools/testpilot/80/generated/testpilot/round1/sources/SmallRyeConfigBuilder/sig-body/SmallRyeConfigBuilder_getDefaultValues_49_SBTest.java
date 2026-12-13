package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultValues_49_SBTest {

    @Test
    public void testGetDefaultValues() {
        // Arrange: create a builder and add a couple of default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "123")
                .withDefaultValue("another.prop", "abc");

        // Act: retrieve the default values map
        Map<String, String> defaults = builder.getDefaultValues();

        // Assert: the map is not null, has the expected size and contains the expected entries
        assertNotNull("Default values map should not be null", defaults);
        assertEquals("Default values map should contain exactly 2 entries", 2, defaults.size());
        assertEquals("Value for 'my.prop' should be '123'", "123", defaults.get("my.prop"));
        assertEquals("Value for 'another.prop' should be 'abc'", "abc", defaults.get("another.prop"));

        // Additionally verify that the returned map is a live view (modifying it reflects in the builder)
        defaults.put("new.prop", "newValue");
        assertEquals("Builder should reflect changes made to the returned map",
                "newValue", builder.getDefaultValues().get("new.prop"));
    }
}
