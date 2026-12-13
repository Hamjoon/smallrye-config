package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLocation_12_SBUTest {

    @Test
    public void testGetLocation() {
        // Scenario 1 – line number is present (>=0)
        ConfigValue withLine = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withLineNumber(42)
                .build();
        assertEquals("mySource:42", withLine.getLocation());

        // Scenario 2 – line number is absent (set to -1)
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withLineNumber(-1)
                .build();
        assertEquals("mySource", withoutLine.getLocation());
    }
}
