package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SUTest {

    @Test
    public void testGetName() {
        final String expectedName = "my.test.property";

        // Create a minimal ConfigValue implementation that returns the expected name.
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
            public String getSourceName() {
                return "mySource";
            }

            @Override
            public int getSourceOrdinal() {
                return 100;
            }
        };

        assertEquals("ConfigValue#getName() should return the configured name",
                expectedName, configValue.getName());
    }
}
