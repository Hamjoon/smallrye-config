package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBUTest {

    @Test
    public void testGetLocation() {
        // case 1: line number is set (>=0)
        ConfigValue withLine = ConfigValue.builder()
                .withName("some.name")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withLineNumber(42)
                .build();

        assertEquals("mySource:42", withLine.getLocation());

        // case 2: line number is -1 (meaning unknown)
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("other.name")
                .withValue("otherValue")
                .withConfigSourceName("mySource")
                .withLineNumber(-1)
                .build();

        assertEquals("mySource", withoutLine.getLocation());
    }
}
