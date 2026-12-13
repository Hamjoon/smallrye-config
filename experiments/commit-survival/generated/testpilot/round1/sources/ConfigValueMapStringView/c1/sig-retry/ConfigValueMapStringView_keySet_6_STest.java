package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#keySet()}.
 */
public class ConfigValueMapStringView_keySet_6_STest {

    @Test
    public void testKeySet() {
        // Prepare a deterministic set of keys
        Set<String> expectedKeys = new HashSet<>(Arrays.asList("first", "second", "third"));

        // Mock the underlying map that {@code ConfigValueMapStringView} wraps.
        // The original code expected a {@code ConfigValueMap}, but in the current
        // version of SmallRye Config the view wraps a {@code Map<String, ConfigValue>}.
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockUnderlyingMap = (Map<String, ConfigValue>) Mockito.mock(Map.class);
        Mockito.when(mockUnderlyingMap.keySet()).thenReturn(expectedKeys);

        // Create the view that we are testing
        ConfigValueMapStringView view = new ConfigValueMapStringView(mockUnderlyingMap);

        // Invoke keySet() on the view
        Set<String> actualKeys = view.keySet();

        // Verify that the returned set is exactly the one supplied by the underlying map
        assertThat(actualKeys, Matchers.is(expectedKeys));

        // Additionally, ensure that the view forwards the call to the underlying map exactly once
        Mockito.verify(mockUnderlyingMap, Mockito.times(1)).keySet();
    }
}
