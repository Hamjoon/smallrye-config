package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.Arrays;

/**
 * Tests for {@link ConfigValueMapStringView#keySet()}.
 */
public class ConfigValueMapStringView_keySet_6_SBUTest {

    @Test
    public void testKeySet() {
        // Arrange: create a mock delegate map and define its keySet behaviour
        @SuppressWarnings("unchecked")
        Map<String, String> delegate = Mockito.mock(Map.class);
        Set<String> expectedKeys = new HashSet<>(Arrays.asList("first", "second", "third"));
        Mockito.when(delegate.keySet()).thenReturn(expectedKeys);

        // Act: create the view (the constructor expects a delegate map, a prefix and an index)
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);
        Set<String> actualKeys = view.keySet();

        // Assert: the returned set matches the delegate's key set
        assertThat(actualKeys, is(expectedKeys));

        // Verify that the delegate's keySet() method was called exactly once
        Mockito.verify(delegate, Mockito.times(1)).keySet();
    }
}
