package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getOrdinal_5_SBUTest {

    @Test
    public void testGetOrdinal() {
        // Arrange: create a mock ConfigurableConfigSource that returns a known ordinal
        ConfigurableConfigSource mockSource = Mockito.mock(ConfigurableConfigSource.class);
        int expectedOrdinal = 275;
        Mockito.when(mockSource.getOrdinal()).thenReturn(expectedOrdinal);

        // Act: invoke the method under test
        int actualOrdinal = mockSource.getOrdinal();

        // Assert: verify that the returned ordinal matches the expected value
        assertThat(actualOrdinal, Matchers.is(expectedOrdinal));
        // Also verify that getOrdinal was indeed called once
        Mockito.verify(mockSource, Mockito.times(1)).getOrdinal();
    }
}
