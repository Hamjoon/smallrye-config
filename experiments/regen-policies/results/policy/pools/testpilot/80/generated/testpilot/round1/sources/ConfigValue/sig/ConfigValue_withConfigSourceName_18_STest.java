package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_18_STest {

    @Test
    public void testWithConfigSourceName() {
        // original ConfigValue instance
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "value",            // value
                "rawValue",         // rawValue
                "sourceName",       // sourceName
                100,                // sourceOrdinal
                "oldSourceName");   // configSourceName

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
