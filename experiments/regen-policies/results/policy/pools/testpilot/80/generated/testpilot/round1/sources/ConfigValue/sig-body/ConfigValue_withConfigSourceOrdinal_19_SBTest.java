package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_19_SBTest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Create an original ConfigValue with a known ordinal and other attributes
        ConfigValue original = ConfigValue.builder()
                .withName("test.key")
                .withValue("testValue")
                .withRawValue("rawTestValue")
                .withConfigSourceName("originalSource")
                .withConfigSourceOrdinal(100)
                .build();

        // Invoke the method under test
        ConfigValue modified = original.withConfigSourceOrdinal(200);

        // Verify that a new ConfigValue instance is returned
        assertNotSame("withConfigSourceOrdinal should return a new instance", original, modified);

        // Verify that the ordinal has been updated correctly
        assertEquals("Modified ConfigValue should have the new ordinal", 200, modified.getConfigSourceOrdinal());

        // Verify that the original instance remains unchanged
        assertEquals("Original ConfigValue should retain its original ordinal", 100, original.getConfigSourceOrdinal());

        // Verify that all other properties are preserved
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
    }
}
