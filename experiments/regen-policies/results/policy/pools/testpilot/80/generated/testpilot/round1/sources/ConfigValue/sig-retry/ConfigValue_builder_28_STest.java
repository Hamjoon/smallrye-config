package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_builder_28_STest {

    @Test
    public void testBuilder() {
        // Arrange – define the expected values
        String expectedName = "my.name";
        String expectedValue = "myValue";
        String expectedSourceName = "mySource";
        int expectedSourceOrdinal = 123;
        String expectedProfile = "myProfile";

        // Act – build a ConfigValue using the builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue(expectedValue)
                // the builder method for the source name is `withSource` (not `withSourceName`)
                .withSource(expectedSourceName)
                .withSourceOrdinal(expectedSourceOrdinal)
                .withProfile(expectedProfile)
                .build();

        // Assert – verify that all properties have been set correctly
        assertNotNull("ConfigValue should not be null", configValue);
        assertEquals("Name should match", expectedName, configValue.getName());
        assertEquals("Value should match", expectedValue, configValue.getValue());
        assertEquals("Source name should match", expectedSourceName, configValue.getSourceName());
        assertEquals("Source ordinal should match", expectedSourceOrdinal, configValue.getSourceOrdinal());
        assertEquals("Profile should match", expectedProfile, configValue.getProfile());
    }
}
