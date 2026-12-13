package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_28_SBUTest {

    @Test
    public void testToString() {
        // Build a ConfigValue with known data
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .withLineNumber(42)
                .build();

        // Expected string according to the implementation of toString()
        String expected = "ConfigValue{"
                + "name='my.name', "
                + "value='myValue', "
                + "rawValue='myRaw', "
                + "profile='dev', "
                + "configSourceName='mySource', "
                + "configSourceOrdinal=100, "
                + "configSourcePosition=2, "
                + "lineNumber=42"
                + '}';

        // Verify that toString() returns the exact expected representation
        assertEquals(expected, configValue.toString());
    }
}
