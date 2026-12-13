package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigValue_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // A ConfigValue with a non‑null resolved value
        ConfigValue withValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myRaw")
                // source information is optional for this test and omitted to avoid
                // compilation issues with builder methods that may not exist in the
                // version of SmallRye Config used.
                .build();

        assertThat(withValue.getValue(), Matchers.is("myValue"));

        // A ConfigValue whose resolved value is null
        ConfigValue nullValue = ConfigValue.builder()
                .withName("my.prop2")
                .withValue(null)
                .withRawValue(null)
                // source information omitted for the same reason as above
                .build();

        assertNull(nullValue.getValue());
    }
}
