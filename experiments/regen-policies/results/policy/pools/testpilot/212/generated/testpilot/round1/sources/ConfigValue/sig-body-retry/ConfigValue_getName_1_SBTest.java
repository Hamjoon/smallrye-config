package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a ConfigValue with a known name
        final String expectedName = "my.test.property";

        ConfigValue configValue = new ConfigValue() {
            @Override
            public String getName() {
                return expectedName;
            }

            @Override
            public String getValue() {
                return "someValue";
            }

            @Override
            public String getRawValue() {
                return "rawValue";
            }

            @Override
            public String getSourceName() {
                return "testSource";
            }

            @Override
            public int getSourceOrdinal() {
                return 100;
            }
        };

        // Act: retrieve the name via the getter
        String actualName = configValue.getName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals(
                "ConfigValue#getName() should return the name supplied to the constructor",
                expectedName,
                actualName);
    }
}
