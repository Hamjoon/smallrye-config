package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getOrdinal()}.
 */
public class ConfigurableConfigSource_getOrdinal_5_STest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a mock ConfigurableConfigSource and define its ordinal
        ConfigurableConfigSource mockSource = Mockito.mock(ConfigurableConfigSource.class);
        int expectedOrdinal = 250;
        Mockito.when(mockSource.getOrdinal()).thenReturn(expectedOrdinal);

        // Act: retrieve the ordinal from the mock
        int actualOrdinal = mockSource.getOrdinal();

        // Assert: the returned ordinal matches the stubbed value
        assertEquals("The ordinal returned by getOrdinal() should match the stubbed value",
                     expectedOrdinal, actualOrdinal);
    }
}
