package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigValueMapStringView_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: mock the delegate map that stores raw String values
        @SuppressWarnings("unchecked")
        Map<String, String> delegate = mock(Map.class);
        // Stub the delegate's containsKey behaviour
        when(delegate.containsKey("present")).thenReturn(true);
        when(delegate.containsKey("absent")).thenReturn(false);
        when(delegate.containsKey(null)).thenReturn(false);
        // Stub get to avoid NPEs (the actual value is irrelevant for containsKey)
        when(delegate.get(anyString())).thenReturn("dummy");

        // Create the view that delegates to the mocked map.
        // The constructor expects: Map<String,String> delegate, String prefix, int depth.
        // Using an empty prefix and depth 0 makes the view behave as a direct pass‑through.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // Act & Assert
        assertTrue("Key 'present' should be reported as present", view.containsKey("present"));
        assertFalse("Key 'absent' should be reported as absent", view.containsKey("absent"));
        assertFalse("Null key should be reported as absent", view.containsKey(null));

        // Verify that the delegate's containsKey was invoked exactly once per call
        verify(delegate, times(1)).containsKey("present");
        verify(delegate, times(1)).containsKey("absent");
        verify(delegate, times(1)).containsKey(null);
        verifyNoMoreInteractions(delegate);
    }
}
