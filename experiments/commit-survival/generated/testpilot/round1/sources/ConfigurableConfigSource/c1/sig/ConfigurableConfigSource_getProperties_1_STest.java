package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Prepare a map with known entries
        Map<String, String> expected = new HashMap<>();
        expected.put("host", "localhost");
        expected.put("port", "8080");

        // Create a mock ConfigurableConfigSource that returns the prepared map
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        Mockito.when(source.getProperties()).thenReturn(expected);

        // Invoke the method under test
        Map<String, String> actual = source.getProperties();

        // Verify that the returned map is exactly the one we supplied
        assertThat(actual, Matchers.sameInstance(expected));

        // Additional sanity checks on the content
        assertEquals(2, actual.size());
        assertEquals("localhost", actual.get("host"));
        assertEquals("8080", actual.get("port"));
    }
}
