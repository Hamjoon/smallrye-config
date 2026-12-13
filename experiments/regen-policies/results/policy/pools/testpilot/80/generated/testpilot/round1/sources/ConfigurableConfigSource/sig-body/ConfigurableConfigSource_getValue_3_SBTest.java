package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getValue(String)}.
 * The default method in the source returns {@code null}, so this test verifies that behaviour.
 */
public class ConfigurableConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Create a mock that calls real methods – this will invoke the default implementation
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // The default implementation should always return null regardless of the key
        String result = source.getValue("any.property.name");
        assertThat("Default getValue should return null for any key", result, Matchers.nullValue());

        // Also verify that a different key also yields null
        assertThat(source.getValue("another.key"), Matchers.nullValue());
    }
}
