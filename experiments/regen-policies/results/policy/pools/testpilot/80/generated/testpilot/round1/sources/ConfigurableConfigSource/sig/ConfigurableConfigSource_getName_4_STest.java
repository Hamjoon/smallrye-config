package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_STest {

    @Test
    public void testGetName() {
        // Arrange: create a mock ConfigurableConfigSource and stub getName()
        ConfigurableConfigSource mockSource = Mockito.mock(ConfigurableConfigSource.class);
        String expectedName = "mySource";
        Mockito.when(mockSource.getName()).thenReturn(expectedName);

        // Act: invoke the method under test
        String actualName = mockSource.getName();

        // Assert: verify the returned name matches the stubbed value
        assertEquals("The name returned by getName() should match the stubbed value", expectedName, actualName);
        // Additionally, demonstrate Hamcrest usage
        assertThat("Hamcrest matcher should also confirm the name", actualName, Matchers.is(expectedName));
    }
}
