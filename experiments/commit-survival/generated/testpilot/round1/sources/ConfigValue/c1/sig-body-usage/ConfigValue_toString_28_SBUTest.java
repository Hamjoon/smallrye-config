package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_28_SBUTest {

    @Test
    public void testToString() {
        // Build a ConfigValue instance with known data
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withProfile("myProfile")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .withLineNumber(42)
                .build();

        // Expected string representation – must match the implementation in ConfigValue#toString()
        String expected = "ConfigValue{"
                + "name='my.name', "
                + "value='myValue', "
                + "rawValue='myRaw', "
                + "profile='myProfile', "
                + "configSourceName='mySource', "
                + "configSourceOrdinal=100, "
                + "configSourcePosition=2, "
                + "lineNumber=42"
                + '}';

        // Verify that toString returns exactly the expected format
        assertEquals("ConfigValue#toString() should produce the expected representation",
                expected, configValue.toString());

        // Additional sanity checks – each field should be present in the string
        String actual = configValue.toString();
        assertTrue(actual.contains("name='my.name'"));
        assertTrue(actual.contains("value='myValue'"));
        assertTrue(actual.contains("rawValue='myRaw'"));
        assertTrue(actual.contains("profile='myProfile'"));
        assertTrue(actual.contains("configSourceName='mySource'"));
        assertTrue(actual.contains("configSourceOrdinal=100"));
        assertTrue(actual.contains("configSourcePosition=2"));
        assertTrue(actual.contains("lineNumber=42"));
    }
}
