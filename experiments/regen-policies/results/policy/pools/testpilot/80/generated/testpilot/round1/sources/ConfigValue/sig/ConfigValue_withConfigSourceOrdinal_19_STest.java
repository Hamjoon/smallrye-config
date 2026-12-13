package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_19_STest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // original ConfigValue
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "myValue",          // value
                "myRawValue",       // raw value
                "mySource",         // source name
                100                 // source ordinal
        );

        // change the source ordinal
        int newOrdinal = 250;
        ConfigValue changed = original.withConfigSourceOrdinal(newOrdinal);

        // the returned instance must be a different object
        assertNotSame("withConfigSourceOrdinal should return a new instance", original, changed);

        // the ordinal must be updated
        assertEquals("The source ordinal should be updated", newOrdinal, changed.getSourceOrdinal());

        // all other properties must stay the same
        assertEquals("Name must stay unchanged", original.getName(), changed.getName());
        assertEquals("Value must stay unchanged", original.getValue(), changed.getValue());
        assertEquals("Raw value must stay unchanged", original.getRawValue(), changed.getRawValue());
        assertEquals("Source name must stay unchanged", original.getSourceName(), changed.getSourceName());

        // original instance must remain unchanged
        assertEquals("Original source ordinal must stay unchanged", 100, original.getSourceOrdinal());
    }
}
