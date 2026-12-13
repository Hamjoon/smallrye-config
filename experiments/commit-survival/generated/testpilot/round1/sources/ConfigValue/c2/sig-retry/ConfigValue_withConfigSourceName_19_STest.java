package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_19_STest {

    @Test
    public void testWithConfigSourceName() {
        // original ConfigValue instance created via the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("123")                  // value
                .withRawValue("123")               // rawValue
                .withConfigSourceName("originalSource") // configSourceName
                .withConfigSourceOrdinal(100)      // configSourceOrdinal
                .build();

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
