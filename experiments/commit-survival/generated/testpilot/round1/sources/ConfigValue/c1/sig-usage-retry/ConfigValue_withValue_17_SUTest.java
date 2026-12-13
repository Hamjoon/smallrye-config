package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_17_SUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes.
        // Note: the builder in the current SmallRye Config version does not expose a
        // withSourceName(...) method, so we omit it. The source name will be null,
        // which is acceptable for this test – we only need to verify that the
        // withValue(...) method copies all other attributes unchanged.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withRawValue("originalRaw")
                .withSourceOrdinal(100)
                .build();

        // Change only the value using withValue(...)
        ConfigValue changed = original.withValue("newValue");

        // Verify a new instance is returned
        assertNotSame("withValue should return a new ConfigValue instance", original, changed);

        // Verify the value has been replaced
        assertEquals("newValue", changed.getValue());

        // Verify all other attributes are unchanged
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getSourceName(), changed.getSourceName());
        assertEquals(original.getSourceOrdinal(), changed.getSourceOrdinal());
    }
}
