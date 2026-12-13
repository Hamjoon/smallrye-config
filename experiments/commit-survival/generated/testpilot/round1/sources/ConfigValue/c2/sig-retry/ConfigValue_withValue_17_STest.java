package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_17_STest {

    @Test
    public void testWithValue() {
        // Arrange: create an original ConfigValue with a full set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("oldValue")        // value
                .withRawValue("oldRawValue")   // rawValue
                .withSourceName("mySource")    // sourceName
                .withSourceOrdinal(100)        // sourceOrdinal
                .withProfile("dev")            // profile
                .build();

        // Act: create a new ConfigValue with a different value
        ConfigValue updated = original.withValue("newValue");

        // Assert: the new instance has the new value
        assertEquals("newValue", updated.getValue());

        // Assert: all other properties are unchanged
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals(original.getProfile(), updated.getProfile());

        // Assert: the original instance is unchanged (immutability)
        assertEquals("oldValue", original.getValue());
        assertNotSame(original, updated);
    }
}
