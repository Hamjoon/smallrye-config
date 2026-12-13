package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#containsValue(Object)}.
 */
public class ConfigValueMapStringView_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // --------------------------------------------------------------------
        // Prepare a mock delegate map that the view will delegate to.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, String> delegate = Mockito.mock(Map.class);
        // The constructor of ConfigValueMapStringView expects a delegate map,
        // a prefix (String) and an ordinal (int). For the purpose of this test
        // the prefix can be empty and the ordinal can be zero.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // --------------------------------------------------------------------
        // 1) Passing a null argument – should delegate to containsValue(null).
        // --------------------------------------------------------------------
        Mockito.when(delegate.containsValue(null)).thenReturn(true);
        assertTrue("containsValue(null) should return true when delegate reports true",
                view.containsValue(null));
        Mockito.verify(delegate, Mockito.times(1)).containsValue(null);
        Mockito.reset(delegate);

        // --------------------------------------------------------------------
        // 2) Passing a ConfigValue whose getValue() returns null – should also
        //    delegate to containsValue(null).
        // --------------------------------------------------------------------
        ConfigValue cvWithNullValue = Mockito.mock(ConfigValue.class);
        Mockito.when(cvWithNullValue.getValue()).thenReturn(null);
        Mockito.when(delegate.containsValue(null)).thenReturn(false);
        assertFalse("containsValue(ConfigValue with null inner value) should return false when delegate reports false",
                view.containsValue(cvWithNullValue));
        Mockito.verify(delegate, Mockito.times(1)).containsValue(null);
        Mockito.reset(delegate);

        // --------------------------------------------------------------------
        // 3) Passing a ConfigValue with a non‑null value – should delegate to
        //    containsValue(the inner value).
        // --------------------------------------------------------------------
        ConfigValue cvWithValue = Mockito.mock(ConfigValue.class);
        String inner = "expectedValue";
        Mockito.when(cvWithValue.getValue()).thenReturn(inner);
        Mockito.when(delegate.containsValue(inner)).thenReturn(true);
        assertTrue("containsValue(ConfigValue with non‑null inner value) should return true when delegate reports true",
                view.containsValue(cvWithValue));
        Mockito.verify(delegate, Mockito.times(1)).containsValue(inner);
    }
}
