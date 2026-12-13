package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_20_STest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Arrange: create a ConfigValue with known data
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "myValue",          // value
                "myRaw",            // rawValue
                "mySource",         // sourceName
                100,                // sourceOrdinal
                200,                // configSourceOrdinal
                "dev"               // profile
        );

        // Act: create a new ConfigValue with a different configSourceOrdinal
        int newOrdinal = 999;
        ConfigValue updated = original.withConfigSourceOrdinal(newOrdinal);

        // Assert: the new ConfigValue has the updated ordinal
        assertEquals("ConfigSourceOrdinal should be updated", newOrdinal, updated.getConfigSourceOrdinal());

        // Assert: all other properties remain unchanged
        assertEquals("Name should stay the same", original.getName(), updated.getName());
        assertEquals("Value should stay the same", original.getValue(), updated.getValue());
        assertEquals("RawValue should stay the same", original.getRawValue(), updated.getRawValue());
        assertEquals("SourceName should stay the same", original.getSourceName(), updated.getSourceName());
        assertEquals("SourceOrdinal should stay the same", original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals("Profile should stay the same", original.getProfile(), updated.getProfile());

        // Assert: the original instance is unchanged
        assertEquals("Original ConfigSourceOrdinal should remain unchanged", 200, original.getConfigSourceOrdinal());
    }
}
