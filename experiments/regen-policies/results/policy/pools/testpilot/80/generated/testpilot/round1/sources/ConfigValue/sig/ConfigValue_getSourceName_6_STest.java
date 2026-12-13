package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigValue#getSourceName()}.
 */
public class ConfigValue_getSourceName_6_STest {

    @Test
    public void testGetSourceName() {
        // Build a ConfigValue with a known source name
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Verify that getSourceName() returns the expected value
        assertThat(configValue.getSourceName(), Matchers.is("mySource"));
    }
}
