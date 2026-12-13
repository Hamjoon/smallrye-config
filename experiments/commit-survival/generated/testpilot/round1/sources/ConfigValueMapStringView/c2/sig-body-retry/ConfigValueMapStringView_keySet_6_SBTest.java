package io.smallrye.config;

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
        Map<String, String> delegate = Mockito.mock(Map.class);
        Set<String> expectedKeySet = new HashSet<>(Arrays.asList("first", "second", "third"));
        when(delegate.keySet()).thenReturn(expectedKeySet);

        // Act: instantiate the view and invoke keySet()
        // The constructor of ConfigValueMapStringView expects a Map<String,String>,
        // a prefix (String) and an index (int). For this test the prefix and index
        // are irrelevant, so we pass an empty string and 0.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);
        Set<String> actualKeySet = view.keySet();

        // Assert: the returned set should be exactly the one supplied by the delegate
        assertSame("keySet should return the delegate's key set instance", expectedKeySet, actualKeySet);
        // Verify that the delegate's keySet method was called exactly once
        verify(delegate).keySet();
    }
}
