package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SBUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("old")
                .withRawValue("oldRaw")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Invoke the method under test
        ConfigValue modified = original.withValue("new");

        // The method must return a *new* instance
        assertNotSame("withValue should return a new ConfigValue instance", original, modified);

        // All attributes except the value must be preserved
        assertEquals("my.prop", modified.getName());
        assertEquals("new", modified.getValue());
        assertEquals("oldRaw", modified.getRawValue());
        assertEquals("mySource", modified.getSourceName());
        assertEquals(100, modified.getSourceOrdinal());

        // The original instance must stay unchanged (immutability)
        assertEquals("old", original.getValue());
        assertEquals("oldRaw", original.getRawValue());
    }
}
