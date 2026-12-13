package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigValueMapStringView_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: mock the delegate map
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> delegate = mock(Map.class);
        ConfigValue dummyValue = mock(ConfigValue.class);

        // Stub the delegate's containsKey behaviour
        when(delegate.containsKey("present")).thenReturn(true);
        when(delegate.containsKey("absent")).thenReturn(false);
        when(delegate.containsKey(null)).thenReturn(false);
        // (the value returned for get is irrelevant for containsKey, but we stub it to avoid accidental NPEs)
        when(delegate.get(anyString())).thenReturn(dummyValue);

        // Create the view that delegates to the mocked map
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate);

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
