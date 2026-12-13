package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValue_29_SBTest {

    @Test
    public void testWithDefaultValue() {
        // Create a builder and register a default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "defaultValue");

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // The default value should be visible when the property is not supplied by any other source
        String actual = config.getValue("my.prop", String.class);
        assertEquals("defaultValue", actual);
    }
}
