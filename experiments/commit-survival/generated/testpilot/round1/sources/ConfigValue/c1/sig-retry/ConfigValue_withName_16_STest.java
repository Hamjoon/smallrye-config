package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withName_16_STest {

    @Test
    public void testWithName() {
        // Arrange: create an original ConfigValue with known properties using the builder
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")   // name
                .withValue("someValue")       // value
                .withRawValue("rawValue")     // rawValue
                .withSourceOrdinal(100)       // sourceOrdinal
                .withSourceName("mySource")   // sourceName
                .withProfile("dev")           // profile
                .build();

        // Act: create a new ConfigValue with a different name
        ConfigValue renamed = original.withName("new.name");

        // Assert: the new instance has the new name
        assertEquals("new.name", renamed.getName());

        // Assert: all other properties are unchanged
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getProfile(), renamed.getProfile());

        // Assert: the original instance is untouched
        assertEquals("original.name", original.getName());

        // Assert: the two instances are distinct objects
        assertNotSame(original, renamed);
    }
}
