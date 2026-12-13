package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBTest {

    @Test
    public void testGetLocation() {
        // ConfigValue with a valid line number should include the line number in the location
        ConfigValue withLine = ConfigValue.builder()
                .withName("test.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(42)
                .build();

        assertEquals("mySource:42", withLine.getLocation());

        // ConfigValue with lineNumber == -1 should return only the source name
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("test.prop")
                .withValue("someValue")
                .withConfigSourceName("otherSource")
                .withConfigSourceOrdinal(200)
                .withLineNumber(-1)
                .build();

        assertEquals("otherSource", withoutLine.getLocation());
    }
}
