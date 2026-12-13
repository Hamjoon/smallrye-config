package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withName_16_SBTest {

    @Test
    public void testWithName() {
        // Build an original ConfigValue with the properties that are available in this version
        ConfigValue original = ConfigValue.builder()
                .withName("original.name")
                .withValue("someValue")
                // the builder in this version uses `withSource` instead of `withSourceName`
                .withSource("mySource")
                .withSourceOrdinal(150)
                .withProfile("dev")
                .build();

        // Change the name using the method under test
        ConfigValue renamed = original.withName("new.name");

        // The returned instance must be a different object
        assertNotSame("withName should return a new ConfigValue instance", original, renamed);

        // The name must be updated
        assertEquals("new.name", renamed.getName());

        // All other properties must stay unchanged
        assertEquals(original.getValue(), renamed.getValue());
        assertEquals(original.getSourceName(), renamed.getSourceName());
        assertEquals(original.getSourceOrdinal(), renamed.getSourceOrdinal());
        assertEquals(original.getProfile(), renamed.getProfile());
    }
}
