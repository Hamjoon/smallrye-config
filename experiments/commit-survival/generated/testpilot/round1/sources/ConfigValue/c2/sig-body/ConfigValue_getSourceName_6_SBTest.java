package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_SBTest {

    @Test
    public void testGetSourceName() {
        // Create a minimal concrete ConfigValue implementation that returns a known source name.
        ConfigValue configValue = new ConfigValue() {
            @Override
            public String getName() {
                return "example.name";
            }

            @Override
            public String getValue() {
                return "exampleValue";
            }

            @Override
            public String getRawValue() {
                return "exampleRaw";
            }

            @Override
            public String getConfigSourceName() {
                return "my-config-source";
            }

            @Override
            public int getConfigSourceOrdinal() {
                return 100;
            }
        };

        // Verify that getSourceName() delegates to getConfigSourceName().
        assertEquals("my-config-source", configValue.getSourceName());
    }
}
