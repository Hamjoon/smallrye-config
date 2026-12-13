package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValueMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#keySet()}.
 */
public class ConfigValueMapStringView_keySet_6_STest {

    @Test
    public void testKeySet() {
        // Prepare a deterministic set of keys
        Set<String> expectedKeys = new HashSet<>(Arrays.asList("first", "second", "third"));

        // Mock the underlying ConfigValueMap to return the expected key set
        ConfigValueMap mockConfigValueMap = Mockito.mock(ConfigValueMap.class);
        Mockito.when(mockConfigValueMap.keySet()).thenReturn(expectedKeys);

        // Create the view that we are testing
        ConfigValueMapStringView view = new ConfigValueMapStringView(mockConfigValueMap);

        // Invoke keySet() on the view
        Set<String> actualKeys = view.keySet();

        // Verify that the returned set is exactly the one supplied by the underlying map
        assertThat(actualKeys, Matchers.is(expectedKeys));

        // Additionally, ensure that the view forwards the call to the underlying map exactly once
        Mockito.verify(mockConfigValueMap, Mockito.times(1)).keySet();
    }
}
