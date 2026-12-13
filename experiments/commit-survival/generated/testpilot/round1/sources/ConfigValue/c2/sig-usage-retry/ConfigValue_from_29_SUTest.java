package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_from_29_SUTest {

    @Test
    public void testFrom() {
        // Build an original ConfigValue with a full set of properties.
        // The source name is omitted because the current builder does not expose a
        // withSourceName(...) method in this version of the library.
        ConfigValue original = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withSourceOrdinal(123)
                .withProfile("myProfile")
                .build();

        // Use the builder's from() method to obtain a pre‑populated builder and build a copy.
        ConfigValue copy = ConfigValue.builder()
                .from(original)
                .build();

        // Verify that all properties have been copied correctly.
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getRawValue(), copy.getRawValue());
        assertEquals(original.getSourceName(), copy.getSourceName());
        assertEquals(original.getSourceOrdinal(), copy.getSourceOrdinal());
        assertEquals(original.getProfile(), copy.getProfile());

        // Ensure that the builder returned by from() can be further customised.
        ConfigValue modified = ConfigValue.builder()
                .from(original)
                .withValue("newValue")
                .build();

        // The changed property should reflect the new value, others stay the same.
        assertEquals("newValue", modified.getValue());
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getSourceName(), modified.getSourceName());
        assertEquals(original.getSourceOrdinal(), modified.getSourceOrdinal());
        assertEquals(original.getProfile(), modified.getProfile());
    }
}
