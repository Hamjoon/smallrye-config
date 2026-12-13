package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_26_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigValue with known data
        ConfigValue configValue = new ConfigValue(
                "myName",
                "myValue",
                "myRaw",
                "myProfile",
                "mySource",
                123,
                1,
                42
        );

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
