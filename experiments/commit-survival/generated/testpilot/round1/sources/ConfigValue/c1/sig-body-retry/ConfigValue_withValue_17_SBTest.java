package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withValue_17_SBTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a set of known properties.
        // The builder in the current SmallRye Config version does not expose a
        // `withSourceName` method, so we omit that property here.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("oldValue")
                .withRawValue("rawOld")
                .withSourceOrdinal(200)
                .withProfile("dev")
                .build();

        // Invoke withValue to obtain a new ConfigValue instance.
        ConfigValue updated = original.withValue("newValue");

        // The new instance must be a different object (immutability).
        assertNotSame("withValue should return a new ConfigValue instance", original, updated);

        // The value must be replaced.
        assertEquals("The value should be replaced by the argument", "newValue", updated.getValue());

        // All other properties must stay the same.
        assertEquals("Name must be unchanged", original.getName(), updated.getName());
        assertEquals("Raw value must be unchanged", original.getRawValue(), updated.getRawValue());
        assertEquals("Source ordinal must be unchanged", original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals("Profile must be unchanged", original.getProfile(), updated.getProfile());

        // The original instance must retain its original value.
        assertEquals("Original ConfigValue must keep its original value", "oldValue", original.getValue());
    }
}
