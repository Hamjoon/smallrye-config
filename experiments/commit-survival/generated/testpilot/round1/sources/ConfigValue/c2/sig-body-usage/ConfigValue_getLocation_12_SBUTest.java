package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBUTest {

    @Test
    public void testGetLocation() {
        // Case 1: line number is set (>=0) – location should contain source name and line number
        ConfigValue withLine = ConfigValue.builder()
                .withName("example.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withLineNumber(42)
                .build();

        assertEquals("mySource:42", withLine.getLocation());

        // Case 2: line number is -1 – location should be only the source name
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("another.prop")
                .withValue("otherValue")
                .withConfigSourceName("otherSource")
                .withLineNumber(-1)
                .build();

        assertEquals("otherSource", withoutLine.getLocation());
    }
}
