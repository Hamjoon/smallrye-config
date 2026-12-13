package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SBTest {

    @Test
    public void testWithValue() {
        // Create an original ConfigValue with a full set of metadata
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("oldValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withProfile("dev")
                .build();

        // Invoke the method under test
        ConfigValue updated = original.withValue("newValue");

        // The returned instance must be a different object (immutability)
        assertNotSame("withValue should return a new ConfigValue instance", original, updated);

        // The value must be replaced
        assertEquals("newValue", updated.getValue());

        // All other attributes must stay the same
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal());
        assertEquals(original.getProfile(), updated.getProfile());

        // The original instance must remain unchanged
        assertEquals("oldValue", original.getValue());
    }
}
