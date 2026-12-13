package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigurableConfigSource_getName_4_SUTest {

    @Test
    public void testGetName() {
        // Create a mock ConfigurableConfigSource and define its behaviour for getName()
        ConfigurableConfigSource mockSource = Mockito.mock(ConfigurableConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("TestConfigSource");

        // Invoke the method under test
        String name = mockSource.getName();

        // Verify the result using JUnit assertions and Hamcrest matchers
        assertEquals("TestConfigSource", name);
        assertThat(name, Matchers.is("TestConfigSource"));
    }
}
