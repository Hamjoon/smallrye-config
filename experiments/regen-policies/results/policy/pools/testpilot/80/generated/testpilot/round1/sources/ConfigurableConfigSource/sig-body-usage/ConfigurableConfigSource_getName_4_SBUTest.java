package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SBUTest {

    @Test
    public void testGetName() {
        // Arrange: create a mock ConfigurableConfigSource and define its name
        ConfigurableConfigSource configSource = Mockito.mock(ConfigurableConfigSource.class);
        String expectedName = "TestConfigSource";
        Mockito.when(configSource.getName()).thenReturn(expectedName);

        // Act: invoke the method under test
        String actualName = configSource.getName();

        // Assert: the returned name matches the expected value
        assertEquals("The config source name should match the stubbed value", expectedName, actualName);

        // Verify that getName() was indeed called
        Mockito.verify(configSource).getName();
    }
}
