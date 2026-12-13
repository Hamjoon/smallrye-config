package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_19_STest {

    @Test
    public void testWithConfigSourceName() {
        // original ConfigValue instance
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "123",              // value
                "123",              // rawValue
                "originalSource",  // configSourceName
                100                 // configSourceOrdinal
        );

        // invoke the method under test
        ConfigValue altered = original.withConfigSourceName("newSource");

        // the returned instance must be a different object
        assertNotSame("withConfigSourceName should return a new instance", original, altered);

        // the config source name must be replaced
        assertEquals("newSource", altered.getConfigSourceName());

        // all other properties must stay the same
        assertEquals(original.getName(), altered.getName());
        assertEquals(original.getValue(), altered.getValue());
        assertEquals(original.getRawValue(), altered.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), altered.getConfigSourceOrdinal());

        // original instance must remain unchanged
        assertEquals("originalSource", original.getConfigSourceName());
    }
}
