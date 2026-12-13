package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SBUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes that are
        // supported by the current ConfigValueBuilder API.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("old")
                .withRawValue("oldRaw")
                .withSourceOrdinal(100)          // source name is not set because the builder does not expose it
                .build();

        // Invoke the method under test
        ConfigValue modified = original.withValue("new");

        // The method must return a *new* instance
        assertNotSame("withValue should return a new ConfigValue instance", original, modified);

        // All attributes except the value must be preserved
        assertEquals("my.prop", modified.getName());
        assertEquals("new", modified.getValue());
        assertEquals("oldRaw", modified.getRawValue());
        assertEquals(100, modified.getSourceOrdinal());

        // The source name is not set in the builder, so it should be null and stay null
        assertNull("source name should be null when not provided", modified.getSourceName());

        // The original instance must stay unchanged (immutability)
        assertEquals("old", original.getValue());
        assertEquals("oldRaw", original.getRawValue());
        assertEquals(100, original.getSourceOrdinal());
        assertNull("original source name should be null when not provided", original.getSourceName());
    }
}
