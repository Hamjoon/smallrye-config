package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_28_SBTest {

    @Test
    public void testToString() {
        // Build a ConfigValue instance with known field values using the builder API.
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.name")               // name
                .withValue("myValue")               // value
                .withRawValue("myRaw")              // rawValue
                .withProfile("dev")                 // profile
                .withConfigSourceName("mySource")  // configSourceName
                .withConfigSourceOrdinal(100)      // configSourceOrdinal
                .withConfigSourcePosition(1)       // configSourcePosition
                .withLineNumber(42)                 // lineNumber
                .build();

        // Expected string as defined in ConfigValue#toString()
        String expected = "ConfigValue{name='my.name', value='myValue', rawValue='myRaw', profile='dev', configSourceName='mySource', configSourceOrdinal=100, configSourcePosition=1, lineNumber=42}";

        // Verify that toString() returns the expected representation
        assertEquals(expected, configValue.toString());
    }
}
