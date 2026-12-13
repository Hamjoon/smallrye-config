package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getName_4_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a mock factory – the class name of the mock is what getName() should return
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);

        // Act: obtain the name from the ConfigurableConfigSource
        String actualName = source.getName();

        // Assert: the name must be the fully‑qualified class name of the factory instance
        String expectedName = factory.getClass().getName();
        assertEquals(expectedName, actualName);
        assertThat(actualName, Matchers.equalTo(expectedName));
    }
}
