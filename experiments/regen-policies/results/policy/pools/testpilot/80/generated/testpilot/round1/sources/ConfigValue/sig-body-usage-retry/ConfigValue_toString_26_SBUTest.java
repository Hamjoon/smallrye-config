package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_26_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigValue with known data using the builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("myName")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withProfile("myProfile")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(1)
                .withLineNumber(42)
                .build();

        // Act: obtain the string representation
        String actual = configValue.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ConfigValue{"
                + "name='myName', "
                + "value='myValue', "
                + "rawValue='myRaw', "
                + "profile='myProfile', "
                + "configSourceName='mySource', "
                + "configSourceOrdinal=123, "
                + "configSourcePosition=1, "
                + "lineNumber=42"
                + '}';
        assertEquals(expected, actual);
    }
}
