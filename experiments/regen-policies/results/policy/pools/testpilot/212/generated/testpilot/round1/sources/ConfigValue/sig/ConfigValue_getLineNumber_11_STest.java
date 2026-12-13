package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLineNumber_11_STest {

    @Test
    public void testGetLineNumber() {
        // ConfigValue with an explicit line number
        ConfigValue withLine = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withLineNumber(123)
                .build();

        assertEquals(123, withLine.getLineNumber());

        // ConfigValue without a line number should return the default (-1)
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .build();

        assertEquals(-1, withoutLine.getLineNumber());
    }
}
