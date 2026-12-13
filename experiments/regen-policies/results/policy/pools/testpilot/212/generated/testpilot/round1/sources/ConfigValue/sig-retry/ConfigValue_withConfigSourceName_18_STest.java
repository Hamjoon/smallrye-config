package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_18_STest {

    @Test
    public void testWithConfigSourceName() {
        // original ConfigValue created via the builder (the only public way)
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("myValue")               // value
                .withRawValue("myRaw")              // raw value
                .withSourceName("originalSource")  // config source name
                .withSourceOrdinal(123)             // config source ordinal
                .build();

        // invoke the method under test
        ConfigValue changed = original.withConfigSourceName("newSource");

        // the returned instance must be a different object
        assertNotSame("withConfigSourceName should return a new instance", original, changed);

        // fields other than the source name must stay identical
        assertEquals("name must be unchanged", original.getName(), changed.getName());
        assertEquals("value must be unchanged", original.getValue(), changed.getValue());
        assertEquals("raw value must be unchanged", original.getRawValue(), changed.getRawValue());
        assertEquals("source ordinal must be unchanged", original.getSourceOrdinal(), changed.getSourceOrdinal());

        // the source name must be replaced by the supplied one
        assertEquals("source name must be replaced", "newSource", changed.getSourceName());

        // original instance must retain its original source name
        assertEquals("original instance must keep its original source name", "originalSource", original.getSourceName());
    }
}
