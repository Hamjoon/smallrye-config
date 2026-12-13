package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_18_STest {

    @Test
    public void testWithConfigSourceName() {
        // original ConfigValue instance created via the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("value")                // value
                .withRawValue("rawValue")          // rawValue
                .withSourceName("sourceName")      // sourceName
                .withSourceOrdinal(100)            // sourceOrdinal
                .withConfigSourceName("oldSourceName") // configSourceName
                .build();

        // invoke the method under test
        ConfigValue updated = original.withConfigSourceName("newSourceName");

        // the new instance must have the new config source name
        assertEquals("newSourceName", updated.getConfigSourceName());

        // all other properties must be unchanged
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());

        // the original instance must remain unchanged
        assertEquals("oldSourceName", original.getConfigSourceName());
    }
}
