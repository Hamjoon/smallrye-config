package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_20_STest {

    @Test
    public void testWithConfigSourcePosition() {
        // create an original ConfigValue instance using the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")                 // name
                .withValue("myValue")                // value
                .withRawValue("myRawValue")          // raw value
                .withConfigSourceName("mySource")    // config source name
                .withConfigSourceOrdinal(200)        // config source ordinal
                .withConfigSourcePosition(5)         // config source position
                .build();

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
