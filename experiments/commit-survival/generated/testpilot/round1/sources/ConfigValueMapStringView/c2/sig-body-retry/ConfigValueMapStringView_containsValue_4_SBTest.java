package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Mock the delegate map that actually stores the String values
        @SuppressWarnings("unchecked")
        Map<String, String> delegate = Mockito.mock(Map.class);

        // The view requires a prefix and an ordinal in addition to the delegate map.
        // For the purpose of this test they can be any harmless values.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // ---- 1. ConfigValue with a non‑null underlying value ----
        ConfigValue cvWithValue = Mockito.mock(ConfigValue.class);
        Mockito.when(cvWithValue.getValue()).thenReturn("foo");
        Mockito.when(delegate.containsValue("foo")).thenReturn(true);

        assertTrue("containsValue should return true when the underlying map contains the value",
                view.containsValue(cvWithValue));
        Mockito.verify(delegate).containsValue("foo");

        // ---- 2. ConfigValue whose getValue() returns null ----
        ConfigValue cvWithNull = Mockito.mock(ConfigValue.class);
        Mockito.when(cvWithNull.getValue()).thenReturn(null);
        // First call with null should return false, second call (later) will be true
        Mockito.when(delegate.containsValue(null)).thenReturn(false, true);

        assertFalse("containsValue should return false when the underlying map does not contain null",
                view.containsValue(cvWithNull));
        Mockito.verify(delegate, Mockito.times(1)).containsValue(null);

        // ---- 3. Direct null argument ----
        assertTrue("containsValue should return true when the underlying map reports null is present (second stubbed call)",
                view.containsValue(null));
        // Now containsValue(null) should have been called a second time
        Mockito.verify(delegate, Mockito.times(2)).containsValue(null);
    }
}
