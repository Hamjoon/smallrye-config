package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValue_withValue_17_SBUTest {

    @Test
    public void testWithValue() {
        // create an original ConfigValue with a full set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withRawValue("raw-original")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // invoke withValue – should produce a new ConfigValue instance
        ConfigValue changed = original.withValue("new-value");

        // the returned instance must be a ConfigValue
        assertThat(changed, instanceOf(ConfigValue.class));

        // the value must be replaced
        assertEquals("new-value", changed.getValue());

        // all other attributes must stay identical
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getSourceName(), changed.getSourceName());
        assertEquals(original.getSourceOrdinal(), changed.getSourceOrdinal());

        // the original ConfigValue must remain unchanged (immutability)
        assertEquals("original", original.getValue());
        assertEquals("raw-original", original.getRawValue());

        // additionally, verify that the builder used by withValue copies the original
        // (the builder is obtained via ConfigValue.builder().from())
        ConfigValue rebuilt = ConfigValue.builder()
                .from(original)
                .withValue("new-value")
                .build();
        assertThat(rebuilt, equalTo(changed));
    }
}
