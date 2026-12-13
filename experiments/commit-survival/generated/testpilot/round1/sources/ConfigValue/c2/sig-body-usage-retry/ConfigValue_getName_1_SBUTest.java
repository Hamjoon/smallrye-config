package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // Arrange: build a ConfigValue with a known name
        String expectedName = "my.test.property";

        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue("someValue")
                .withRawValue("someRaw")
                // The builder in the current SmallRye Config version does not expose a
                // withSourceName method, and the source name is not required for this test.
                .withSourceOrdinal(200)
                .build();

        // Act: retrieve the name
        String actualName = configValue.getName();

        // Assert: the retrieved name matches the one we set
        assertEquals("ConfigValue#getName() should return the name supplied to the builder",
                expectedName, actualName);
    }
}
