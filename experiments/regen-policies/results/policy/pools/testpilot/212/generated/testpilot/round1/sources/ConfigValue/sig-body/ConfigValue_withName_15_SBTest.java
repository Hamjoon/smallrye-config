package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withName_15_SBTest {

    @Test
    public void testWithName() {
        // Create an original ConfigValue with a set of known properties
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .build();

        // Change only the name using withName
        ConfigValue renamed = original.withName("new.name");

        // The returned instance must be a different object
        assertNotSame("withName should return a new ConfigValue instance", original, renamed);

        // The name must be updated
        assertEquals("new.name", renamed.getName());

        // All other properties must stay the same
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getConfigSourceName(), renamed.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), renamed.getConfigSourceOrdinal());

        // The original instance must retain its original name
        assertEquals("original.name", original.getName());
    }
}
