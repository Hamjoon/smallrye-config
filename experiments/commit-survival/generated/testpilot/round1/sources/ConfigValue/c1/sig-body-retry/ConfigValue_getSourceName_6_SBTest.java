package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_SBTest {

    @Test
    public void testGetSourceName() {
        // Arrange: create a ConfigValue with a known source name using the builder API
        String expectedSourceName = "my-test-config-source";

        ConfigValue configValue = ConfigValue.builder()
                .withName("my.test.property")   // property name
                .withValue("someValue")         // property value
                .withSourceName(expectedSourceName) // config source name
                .withSourceOrdinal(100)         // config source ordinal
                .build();

        // Act: retrieve the source name via the method under test
        String actualSourceName = configValue.getSourceName();

        // Assert: the returned source name must be exactly the one supplied at construction
        assertEquals("ConfigValue#getSourceName() should return the config source name",
                expectedSourceName, actualSourceName);
    }
}
