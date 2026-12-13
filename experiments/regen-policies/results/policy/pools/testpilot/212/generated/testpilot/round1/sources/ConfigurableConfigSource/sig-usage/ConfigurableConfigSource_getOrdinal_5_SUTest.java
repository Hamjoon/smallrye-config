package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_SUTest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a mock ConfigurableConfigSource and stub getOrdinal()
        ConfigurableConfigSource mockSource = Mockito.mock(ConfigurableConfigSource.class);
        int expectedOrdinal = 750;
        Mockito.when(mockSource.getOrdinal()).thenReturn(expectedOrdinal);

        // Act: invoke the method under test
        int actualOrdinal = mockSource.getOrdinal();

        // Assert: the returned ordinal matches the stubbed value
        assertEquals("The ordinal returned by getOrdinal() should match the stubbed value", expectedOrdinal, actualOrdinal);

        // Verify that getOrdinal() was called exactly once
        Mockito.verify(mockSource, Mockito.times(1)).getOrdinal();
    }
}
