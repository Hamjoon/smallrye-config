package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_SBTest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange – build a ConfigValue with a known config source name
        String expectedSourceName = "myConfigSource";

        ConfigValue configValue = new ConfigValueBuilder()
                .withName("some.property")
                .withValue("someValue")
                .withConfigSourceName(expectedSourceName)
                .withConfigSourceOrdinal(200)
                .build();

        // Act – retrieve the config source name
        String actualSourceName = configValue.getConfigSourceName();

        // Assert – the returned name must match the one supplied at construction
        assertEquals("Config source name should be returned unchanged",
                expectedSourceName, actualSourceName);
    }
}
