package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_20_STest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Arrange: create a ConfigValue with known data using the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("myValue")               // value
                .withRawValue("myRaw")              // rawValue
                .withSourceName("mySource")         // sourceName
                .withSourceOrdinal(100)             // sourceOrdinal
                .withConfigSourceOrdinal(200)       // configSourceOrdinal
                .withProfile("dev")                 // profile
                .build();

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
