package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_20_STest {

    @Test
    public void testWithConfigSourcePosition() {
        // create an original ConfigValue instance
        ConfigValue original = new ConfigValue(
                "my.prop",                 // name
                "myValue",                 // value
                "myRawValue",              // raw value
                "mySource",                // config source name
                200,                       // config source ordinal
                5);                        // config source position

        // invoke the method under test
        ConfigValue updated = original.withConfigSourcePosition(10);

        // the returned instance must be a different object
        assertNotSame("withConfigSourcePosition should return a new ConfigValue", original, updated);

        // the original instance must retain its original position
        assertEquals("original config source position must stay unchanged", 5, original.getConfigSourcePosition());

        // the new instance must reflect the supplied position
        assertEquals("updated config source position must be the supplied value", 10, updated.getConfigSourcePosition());

        // all other properties must be identical between the two instances
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal());
    }
}
