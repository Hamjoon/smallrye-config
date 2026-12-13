package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ConfigValueMapStringView_keySet_6_SBTest {

    @Test
    public void testKeySet() {
        // Arrange: create a mock delegate map and a predictable key set
        @SuppressWarnings("unchecked")
        Map<String, Object> delegate = Mockito.mock(Map.class);
        Set<String> expectedKeySet = new HashSet<>(Arrays.asList("first", "second", "third"));
        when(delegate.keySet()).thenReturn(expectedKeySet);

        // Act: instantiate the view and invoke keySet()
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate);
        Set<String> actualKeySet = view.keySet();

        // Assert: the returned set should be exactly the one supplied by the delegate
        assertSame("keySet should return the delegate's key set instance", expectedKeySet, actualKeySet);
        // Verify that the delegate's keySet method was called exactly once
        verify(delegate).keySet();
    }
}
