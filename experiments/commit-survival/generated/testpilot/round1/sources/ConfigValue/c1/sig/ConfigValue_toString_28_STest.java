package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_28_STest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigValue with known data
        ConfigValue configValue = new ConfigValue(
                "my.prop",          // name
                "myValue",          // value
                "myRaw",            // rawValue
                "mySource",         // sourceName
                42                  // sourceOrdinal
        );

        // Act: obtain the string representation
        String result = configValue.toString();

        // Assert: the format must match the expected pattern
        String expected = "ConfigValue{name='my.prop', value='myValue', rawValue='myRaw', sourceName='mySource', sourceOrdinal=42}";
        assertEquals("ConfigValue.toString() should produce the expected format", expected, result);
        // Additional sanity checks
        assertNotNull("toString() must not return null", result);
        assertTrue("Result should contain the property name", result.contains("my.prop"));
        assertTrue("Result should contain the source name", result.contains("mySource"));
    }
}
