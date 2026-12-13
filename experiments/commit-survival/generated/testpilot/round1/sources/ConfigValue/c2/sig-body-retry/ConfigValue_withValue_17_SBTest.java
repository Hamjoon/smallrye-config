package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_17_SBTest {

    @Test
    public void testWithValue() {
        // Create an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("old")
                .withRawValue("oldRaw")
                // The builder in the current SmallRye Config version does not expose a
                // withSourceName method, so we omit it. The source name will be null,
                // which is acceptable for this test.
                .withSourceOrdinal(200)
                .withProfile("dev")
                .build();

        // Invoke the method under test
        ConfigValue updated = original.withValue("new");

        // The returned instance must be a different object
        assertNotSame("withValue should return a new ConfigValue instance", original, updated);

        // Fields that must stay unchanged
        assertEquals("Name must be preserved", original.getName(), updated.getName());
        assertEquals("Source name must be preserved", original.getSourceName(), updated.getSourceName());
        assertEquals("Source ordinal must be preserved", original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals("Profile must be preserved", original.getProfile(), updated.getProfile());

        // Fields that must reflect the new value
        assertEquals("Value must be updated", "new", updated.getValue());
        assertEquals("Raw value must be updated to the same new value", "new", updated.getRawValue());

        // Original instance must remain unchanged
        assertEquals("Original value must stay unchanged", "old", original.getValue());
        assertEquals("Original raw value must stay unchanged", "oldRaw", original.getRawValue());
    }
}
