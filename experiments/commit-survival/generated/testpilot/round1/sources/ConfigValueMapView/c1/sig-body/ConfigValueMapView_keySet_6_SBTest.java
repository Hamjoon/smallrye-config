package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapView#keySet()}.
 */
public class ConfigValueMapView_keySet_6_SBTest {

    @Test
    public void testKeySet() {
        // Arrange – create a mock delegate map and define its keySet behaviour
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> delegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);
        Set<String> expectedKeySet = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        Mockito.when(delegate.keySet()).thenReturn(expectedKeySet);

        // Act – create the view and invoke keySet()
        ConfigValueMapView view = new ConfigValueMapView(delegate);
        Set<String> actualKeySet = view.keySet();

        // Assert – the view should return exactly the delegate's key set
        assertSame("The returned Set should be the same instance as the delegate's keySet", expectedKeySet, actualKeySet);
        assertEquals("The returned Set should contain the expected keys", expectedKeySet, actualKeySet);
        // Verify that the delegate's keySet method was indeed called
        Mockito.verify(delegate).keySet();
    }
}
