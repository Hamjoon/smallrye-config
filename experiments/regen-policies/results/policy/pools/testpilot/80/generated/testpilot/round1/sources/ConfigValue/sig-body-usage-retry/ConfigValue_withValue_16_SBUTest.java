package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SBUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes.
        // The current SmallRye Config version does not expose a
        // `withSourceName` method on the builder, so we omit it.
        // The source name will therefore be `null`, which is fine for
        // this test – we only need to verify that the value is replaced
        // while all other attributes stay the same.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withRawValue("originalRaw")
                .withSourceOrdinal(100)
                .build();

        // Invoke the method under test
        ConfigValue modified = original.withValue("newValue");

        // The method must return a *new* ConfigValue instance
        assertNotSame("withValue should return a new instance", original, modified);

        // The name, source name and source ordinal must be preserved
        assertEquals("Name must be unchanged", original.getName(), modified.getName());
        assertEquals("Source name must be unchanged", original.getSourceName(), modified.getSourceName());
        assertEquals("Source ordinal must be unchanged", original.getSourceOrdinal(), modified.getSourceOrdinal());

        // The raw value must stay the same (only the logical value is replaced)
        assertEquals("Raw value must be unchanged", original.getRawValue(), modified.getRawValue());

        // The logical value must be replaced with the supplied one
        assertEquals("Value must be replaced by the argument", "newValue", modified.getValue());
    }
}
