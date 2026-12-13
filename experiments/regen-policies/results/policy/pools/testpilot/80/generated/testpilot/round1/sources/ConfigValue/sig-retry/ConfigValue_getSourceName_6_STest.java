package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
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
        // Build a ConfigValue with a known source name using the concrete implementation
        ConfigValue configValue = new ConfigValueImpl(
                "my.prop",          // name
                "myValue",          // value
                "myValue",          // rawValue (same as value for this test)
                "mySource",         // sourceName
                100                 // sourceOrdinal
        );

        // Verify that getSourceName() returns the expected value
        assertThat(configValue.getSourceName(), Matchers.is("mySource"));
    }
}
