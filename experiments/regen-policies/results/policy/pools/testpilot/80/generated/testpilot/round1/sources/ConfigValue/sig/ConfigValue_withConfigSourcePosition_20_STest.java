package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_20_STest {

    @Test
    public void testWithConfigSourcePosition() {
        // original ConfigValue with a known position
        ConfigValue original = new ConfigValue(
                "my.prop",                 // name
                "value",                   // value
                "rawValue",                // rawValue
                "mySource",                // sourceName
                100,                       // sourceOrdinal
                5,                         // configSourcePosition
                "dev"                      // profile
        );

        // invoke the method under test
        ConfigValue updated = original.withConfigSourcePosition(10);

        // the returned instance must be a different object
        assertNotSame("withConfigSourcePosition should return a new ConfigValue instance", original, updated);

        // the position must be updated
        assertEquals("Config source position should be updated to the supplied value", 10, updated.getConfigSourcePosition());

        // all other properties must stay the same
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals(original.getProfile(), updated.getProfile());

        // original instance must remain unchanged
        assertEquals("Original ConfigValue must retain its original position", 5, original.getConfigSourcePosition());
    }
}
