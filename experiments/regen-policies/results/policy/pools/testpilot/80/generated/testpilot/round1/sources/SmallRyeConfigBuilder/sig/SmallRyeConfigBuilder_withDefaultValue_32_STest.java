package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValue_32_STest {

    @Test
    public void testWithDefaultValue() {
        // Arrange: create a builder and register a default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "defaultValue");

        // Act: build the configuration
        SmallRyeConfig config = builder.build();

        // Assert: the default value is present and returned as a String
        assertEquals("defaultValue", config.getValue("my.prop", String.class));

        // Also verify that the optional API returns the same default
        assertTrue(config.getOptionalValue("my.prop", String.class).isPresent());
        assertEquals("defaultValue", config.getOptionalValue("my.prop", String.class).get());
    }
}
