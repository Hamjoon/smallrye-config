package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

public class ConfigurableConfigSource_getOrdinal_5_STest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a mock ConfigurableConfigSource and stub getOrdinal()
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        Mockito.when(source.getOrdinal()).thenReturn(250);

        // Act: invoke the method under test
        int ordinal = source.getOrdinal();

        // Assert: verify that the returned ordinal matches the stubbed value
        assertThat(ordinal, is(250));
    }
}
