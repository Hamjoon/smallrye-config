package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLineNumber_11_SBTest {

    @Test
    public void testGetLineNumber() {
        int expectedLineNumber = 42;

        ConfigValue configValue = ConfigValue.builder()
                .withName("sample.property")
                .withValue("sampleValue")
                .withConfigSourceName("sampleSource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(expectedLineNumber)
                .build();

        assertEquals("The line number should match the value supplied to the builder",
                expectedLineNumber, configValue.getLineNumber());
    }
}
