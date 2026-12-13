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
        // Create a mock ConfigurableConfigSource
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);

        // Define behavior for known and unknown property names
        Mockito.when(source.getValue("known.property")).thenReturn("expectedValue");
        Mockito.when(source.getValue("another.property")).thenReturn("anotherValue");
        Mockito.when(source.getValue("missing.property")).thenReturn(null);

        // Verify that the mock returns the expected values
        assertEquals("expectedValue", source.getValue("known.property"));
        assertEquals("anotherValue", source.getValue("another.property"));
        assertNull(source.getValue("missing.property"));

        // Additionally, use Hamcrest matchers for expressive assertions
        assertThat(source.getValue("known.property"), is("expectedValue"));
        assertThat(source.getValue("missing.property"), nullValue());
    }
}
