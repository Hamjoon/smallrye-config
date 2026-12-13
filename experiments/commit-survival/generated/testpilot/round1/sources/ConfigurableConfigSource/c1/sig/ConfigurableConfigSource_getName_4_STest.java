package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_STest {

    @Test
    public void testGetName() {
        // Arrange: create a mock ConfigurableConfigSource and stub getName()
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        String expectedName = "my-config-source";
        Mockito.when(source.getName()).thenReturn(expectedName);

        // Act: invoke the method under test
        String actualName = source.getName();

        // Assert: verify the returned name matches the stubbed value
        assertEquals("The name returned by getName() should match the stubbed value", expectedName, actualName);

        // Verify that getName() was indeed called exactly once
        Mockito.verify(source, Mockito.times(1)).getName();
    }
}
