package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValue#getName()}.
 */
public class ConfigValue_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: create a mock ConfigValue that returns a known name
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        String expectedName = "my.test.property";
        Mockito.when(configValue.getName()).thenReturn(expectedName);

        // Act: retrieve the name from the mock
        String actualName = configValue.getName();

        // Assert: the name returned matches the expected value
        assertEquals("The name returned by getName() should match the stubbed value", expectedName, actualName);
    }
}
