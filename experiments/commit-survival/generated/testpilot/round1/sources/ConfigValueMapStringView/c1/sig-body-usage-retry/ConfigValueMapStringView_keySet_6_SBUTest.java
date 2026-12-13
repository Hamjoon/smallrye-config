package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_keySet_6_SBUTest {

    @Test
    public void testKeySet() {
        // ----- arrange -------------------------------------------------------
        // create two mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");
        Mockito.when(cv2.getValue()).thenReturn("value2");

        // underlying delegate map (String -> ConfigValue)
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("first", cv1);
        delegate.put("second", cv2);

        // view under test – the constructor expects the delegate map,
        // a prefix (empty string for no prefix) and an ordinal (e.g. 0)
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // ----- act -----------------------------------------------------------
        Set<String> viewKeySet = view.keySet();

        // ----- assert ---------------------------------------------------------
        // the key set must contain exactly the keys we put in the delegate
        assertEquals("Key set size should match delegate size",
                delegate.keySet().size(), viewKeySet.size());
        assertTrue("Key set should contain 'first'", viewKeySet.contains("first"));
        assertTrue("Key set should contain 'second'", viewKeySet.contains("second"));

        // the view's key set must be equal to the delegate's key set
        assertEquals("view.keySet() must be equal to delegate.keySet()",
                delegate.keySet(), viewKeySet);

        // modifications to the delegate after view creation must be reflected
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv3.getValue()).thenReturn("value3");
        delegate.put("third", cv3);

        // re‑obtain the key set (the original reference may be a live view)
        Set<String> refreshedKeySet = view.keySet();
        assertTrue("After adding a new entry, view.keySet() must contain the new key",
                refreshedKeySet.contains("third"));
        assertEquals("Key set size must now be 3", 3, refreshedKeySet.size());
    }
}
