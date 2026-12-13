package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBUTest {

    @Test
    public void testGetLocation() {
        // Case 1: lineNumber is set (>=0)
        ConfigValue withLine = ConfigValue.builder()
                .withName("test.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withLineNumber(42)
                .build();

        assertEquals("mySource:42", withLine.getLocation());

        // Case 2: lineNumber is -1 (meaning unknown)
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("test.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withLineNumber(-1)
                .build();

        assertEquals("mySource", withoutLine.getLocation());
    }
}
