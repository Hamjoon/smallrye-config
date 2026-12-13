package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Build a ConfigValue with a distinct raw value
        ConfigValue configValue = ConfigValue.builder()
                .withName("example.prop")
                .withValue("resolvedValue")
                .withRawValue("${example.prop}")
                // source name is not part of the builder in this version of the library
                .withSourceOrdinal(200)
                .build();

        // Verify that getRawValue returns exactly the raw value supplied at construction time
        assertEquals("${example.prop}", configValue.getRawValue());
    }
}
