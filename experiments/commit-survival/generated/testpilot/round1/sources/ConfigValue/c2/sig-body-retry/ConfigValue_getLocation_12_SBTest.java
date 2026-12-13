package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBTest {

    @Test
    public void testGetLocation() {
        // When lineNumber is -1 the location must be just the config source name
        ConfigValue cvNoLine = ConfigValue.builder()
                .withName("my.prop")                 // name
                .withValue("myValue")                // value
                .withRawValue("myRawValue")          // rawValue
                .withSourceName("mySource")          // sourceName
                .withSourceOrdinal(100)              // sourceOrdinal
                .withConfigSourceName("mySource")    // configSourceName
                .withConfigSourceOrdinal(100)        // configSourceOrdinal
                .withLineNumber(-1)                  // lineNumber
                .build();
        assertEquals("mySource", cvNoLine.getLocation());

        // When lineNumber is >= 0 the location must be sourceName:lineNumber
        ConfigValue cvWithLine = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myRawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(42)                 // lineNumber
                .build();
        assertEquals("mySource:42", cvWithLine.getLocation());
    }
}
