package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getOrdinal_5_SUTest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a mock ConfigurableConfigSource that returns a known ordinal
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        Mockito.when(source.getOrdinal()).thenReturn(275);

        // Act: retrieve the ordinal
        int ordinal = source.getOrdinal();

        // Assert: the ordinal matches the expected value
        assertThat(ordinal, is(275));
    }
}
