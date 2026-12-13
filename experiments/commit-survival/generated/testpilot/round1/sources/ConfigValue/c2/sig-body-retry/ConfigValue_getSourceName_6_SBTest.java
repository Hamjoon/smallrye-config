package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_SBTest {

    @Test
    public void testGetSourceName() {
        // Build a ConfigValue instance using the provided builder.
        ConfigValue configValue = ConfigValue.builder()
                .withName("example.name")
                .withValue("exampleValue")
                .withRawValue("exampleRaw")
                .withConfigSourceName("my-config-source")
                .withConfigSourceOrdinal(100)
                .build();

        // Verify that getSourceName() delegates to getConfigSourceName().
        assertEquals("my-config-source", configValue.getSourceName());
    }
}
