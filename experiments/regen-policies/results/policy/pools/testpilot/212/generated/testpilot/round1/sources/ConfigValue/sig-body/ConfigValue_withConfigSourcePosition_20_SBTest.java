package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_20_SBTest {

    @Test
    public void testWithConfigSourcePosition() {
        // Create an original ConfigValue with a known position
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        // Change the config source position using the method under test
        ConfigValue updated = original.withConfigSourcePosition(10);

        // Verify a new instance is returned
        assertNotSame("withConfigSourcePosition should return a new ConfigValue instance", original, updated);

        // Verify the position is updated
        assertEquals("Config source position should be updated to the supplied value", 10,
                updated.getConfigSourcePosition());

        // Verify all other properties remain unchanged
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal());
    }
}
