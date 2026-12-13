package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SUTest {

    @Test
    public void testWithValue() {
        // Arrange – create a ConfigValue with known state
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "original",        // value
                100,               // source ordinal
                "mySource",        // source name
                false);            // secret flag

        // Act – change the value
        ConfigValue modified = original.withValue("newValue");

        // Assert – a new instance is returned
        assertNotSame("withValue should return a new ConfigValue instance", original, modified);

        // Assert – all metadata is preserved
        assertEquals("Name must stay the same", original.getName(), modified.getName());
        assertEquals("Source name must stay the same", original.getSourceName(), modified.getSourceName());
        assertEquals("Source ordinal must stay the same", original.getSourceOrdinal(), modified.getSourceOrdinal());
        assertEquals("Secret flag must stay the same", original.isSecret(), modified.isSecret());

        // Assert – the value is replaced
        assertEquals("Value must be replaced with the supplied one", "newValue", modified.getValue());

        // Assert – the original instance is unchanged
        assertEquals("Original value must remain unchanged", "original", original.getValue());
    }
}
