package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBTest {

    @Test
    public void testGetLocation() {
        // Case 1: lineNumber == -1 → location should be just the config source name
        ConfigValue cvNoLine = ConfigValue.builder()
                .withName("test.prop")
                .withValue("value")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(-1)
                .build();

        assertEquals("mySource", cvNoLine.getLocation());

        // Case 2: lineNumber >= 0 → location should be "sourceName:lineNumber"
        ConfigValue cvWithLine = ConfigValue.builder()
                .withName("test.prop")
                .withValue("value")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(42)
                .build();

        assertEquals("mySource:42", cvWithLine.getLocation());
    }
}
