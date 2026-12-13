package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBTest {

    @Test
    public void testGetLocation() {
        // When lineNumber is -1 the location must be just the config source name
        ConfigValue cvNoLine = new ConfigValue(
                "my.prop",                 // name
                "myValue",                 // value
                "myRawValue",              // rawValue
                "mySource",                // sourceName
                100,                       // sourceOrdinal
                "mySource",                // configSourceName
                100,                       // configSourceOrdinal
                -1                         // lineNumber
        );
        assertEquals("mySource", cvNoLine.getLocation());

        // When lineNumber is >= 0 the location must be sourceName:lineNumber
        ConfigValue cvWithLine = new ConfigValue(
                "my.prop",
                "myValue",
                "myRawValue",
                "mySource",
                100,
                "mySource",
                100,
                42                         // lineNumber
        );
        assertEquals("mySource:42", cvWithLine.getLocation());
    }
}
