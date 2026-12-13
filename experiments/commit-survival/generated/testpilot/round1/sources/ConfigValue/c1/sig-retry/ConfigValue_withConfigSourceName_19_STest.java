package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_19_STest {

    @Test
    public void testWithConfigSourceName() {
        // create an original ConfigValue instance using the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.name")               // name
                .withValue("myValue")               // value
                .withRawValue("myRaw")              // raw value
                .withConfigSourceName("originalSource") // config source name
                .withConfigSourceOrdinal(123)      // config source ordinal
                .build();

        // invoke the method under test
        ConfigValue modified = original.withConfigSourceName("newSource");

        // the original instance must stay unchanged
        assertEquals("originalSource", original.getConfigSourceName());

        // the returned instance must contain the new config source name
        assertEquals("newSource", modified.getConfigSourceName());

        // all other properties must be identical
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());

        // the method must return a new instance, not the same object
        assertNotSame(original, modified);
    }
}
