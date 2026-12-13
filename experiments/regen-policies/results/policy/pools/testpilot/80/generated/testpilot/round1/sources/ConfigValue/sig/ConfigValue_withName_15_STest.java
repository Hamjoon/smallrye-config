package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withName_15_STest {

    @Test
    public void testWithName() {
        // Arrange: create an original ConfigValue with known properties
        ConfigValue original = new ConfigValue(
                "original.name",          // name
                "theValue",               // value
                "theRawValue",            // rawValue
                "mySource",               // sourceName
                200);                     // sourceOrdinal

        // Act: create a new ConfigValue with a different name
        ConfigValue renamed = original.withName("new.name");

        // Assert: the new ConfigValue has the new name
        assertEquals("new.name", renamed.getName());

        // Assert: all other properties are unchanged
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getRawValue(), renamed.getRawValue());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());

        // Assert: the original ConfigValue is still unchanged
        assertEquals("original.name", original.getName());
    }
}
