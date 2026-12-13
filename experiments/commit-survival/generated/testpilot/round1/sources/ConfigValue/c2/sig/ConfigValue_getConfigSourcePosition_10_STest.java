package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_STest {

    @Test
    public void testGetConfigSourcePosition() {
        // Arrange: build a ConfigValue with a known source position
        ConfigValue configValue = ConfigValue.builder()
                .withName("example.property")
                .withValue("exampleValue")
                .withConfigSourcePosition(42)
                .build();

        // Act: retrieve the position
        int position = configValue.getConfigSourcePosition();

        // Assert: the returned position matches the one we set
        assertEquals("The config source position should be the value supplied to the builder", 42, position);
    }
}
