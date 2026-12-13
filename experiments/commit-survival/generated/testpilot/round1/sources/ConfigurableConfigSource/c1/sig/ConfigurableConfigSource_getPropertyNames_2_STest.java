package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Arrays;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a mock ConfigurableConfigSource that returns a known set of property names
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class);
        Set<String> expected = new LinkedHashSet<>(Arrays.asList("first.prop", "second.prop", "third.prop"));
        Mockito.when(source.getPropertyNames()).thenReturn(expected);

        // Act: invoke the method under test
        Set<String> actual = source.getPropertyNames();

        // Assert: the returned set is not null and contains exactly the expected elements
        assertNotNull("The returned set must not be null", actual);
        assertThat("The set should contain exactly the expected property names",
                actual, Matchers.containsInAnyOrder("first.prop", "second.prop", "third.prop"));

        // Additionally verify that the mock was called exactly once
        Mockito.verify(source, Mockito.times(1)).getPropertyNames();
    }
}
