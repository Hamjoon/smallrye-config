package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValue_32_SBTest {

    @Test
    public void testWithDefaultValue() {
        // Arrange: create a builder and register a default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.test.property", "defaultValue");

        // Act: build the configuration
        SmallRyeConfig config = builder.build();

        // Assert: the default value is present and can be retrieved
        String value = config.getValue("my.test.property", String.class);
        assertEquals("defaultValue", value);
    }
}
