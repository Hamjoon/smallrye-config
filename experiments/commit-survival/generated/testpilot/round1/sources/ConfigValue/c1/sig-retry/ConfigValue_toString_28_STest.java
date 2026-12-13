package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_28_STest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigValue with known data using the builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withSourceName("mySource")
                .withSourceOrdinal(42)
                .build();

        // Act: obtain the string representation
        String result = configValue.toString();

        // Assert: basic sanity checks
        assertNotNull("toString() must not return null", result);
        assertTrue("Result should contain the class name", result.contains("ConfigValue"));
        assertTrue("Result should contain the property name", result.contains("my.prop"));
        assertTrue("Result should contain the property value", result.contains("myValue"));
        assertTrue("Result should contain the raw value", result.contains("myRaw"));
        assertTrue("Result should contain the source name", result.contains("mySource"));
        assertTrue("Result should contain the source ordinal", result.contains("42"));
    }
}
