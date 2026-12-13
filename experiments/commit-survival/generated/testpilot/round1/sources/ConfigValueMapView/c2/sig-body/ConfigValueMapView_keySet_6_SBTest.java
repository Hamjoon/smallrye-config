package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link ConfigValueMapView#keySet()}.
 */
public class ConfigValueMapView_keySet_6_SBTest {

    @Test
    public void testKeySet() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> delegate = Mockito.mock(Map.class);

        Set<String> expectedKeySet = new HashSet<>();
        expectedKeySet.add("alpha");
        expectedKeySet.add("beta");
        expectedKeySet.add("gamma");

        Mockito.when(delegate.keySet()).thenReturn(expectedKeySet);

        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // ----- act -----------------------------------------------------------
        Set<String> actualKeySet = view.keySet();

        // ----- assert --------------------------------------------------------
        // The view should return exactly the same Set instance supplied by the delegate.
        assertSame("keySet() must return the delegate's Set instance", expectedKeySet, actualKeySet);

        // Verify that the delegate's keySet() method was indeed invoked.
        Mockito.verify(delegate).keySet();
    }
}
