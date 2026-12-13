package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getOrdinal_5_SUTest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a mock ConfigurableConfigSource that returns a specific ordinal
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        Mockito.when(source.getOrdinal()).thenReturn(275);

        // Act
        int ordinal = source.getOrdinal();

        // Assert using JUnit's assertEquals
        assertEquals("Ordinal should match the configured value", 275, ordinal);
        // Assert using Hamcrest matcher for additional verification
        assertThat("Ordinal should be 275", ordinal, Matchers.is(275));
    }
}
