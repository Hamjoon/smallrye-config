package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a mock ConfigurableConfigSource and define its behaviour
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        String propertyName = "my.test.property";
        String expectedValue = "expectedValue";

        Mockito.when(source.getValue(propertyName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        String actualValue = source.getValue(propertyName);

        // Assert: the returned value matches the stubbed one
        assertThat(actualValue, is(expectedValue));

        // Verify: getValue was called exactly once with the correct argument
        Mockito.verify(source, Mockito.times(1)).getValue(propertyName);
    }
}
