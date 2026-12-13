package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ConfigValue_getLineNumber_11_SBTest {

    @Test
    public void testGetLineNumber() {
        int expectedLineNumber = 123;

        ConfigValue configValue = ConfigValue.builder()
                .withName("test.key")
                .withValue("testValue")
                .withSourceName("testSource")
                .withSourceOrdinal(100)
                .withLineNumber(expectedLineNumber)
                .build();

        assertEquals("The line number should match the value set via the builder",
                expectedLineNumber, configValue.getLineNumber());
    }
}
