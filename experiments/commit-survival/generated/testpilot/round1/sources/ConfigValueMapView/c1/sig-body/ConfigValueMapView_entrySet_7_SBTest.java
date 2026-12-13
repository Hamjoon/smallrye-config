package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigValueMapView_entrySet_7_SBTest {

    @Test
    public void testEntrySet() {
        // ----- arrange -------------------------------------------------------
        // create a delegate map with two entries: one with a non‑null value, one with null
        ConfigValue cvA = Mockito.mock(ConfigValue.class);
        Mockito.when(cvA.getValue()).thenReturn("valueA");

        ConfigValue cvB = Mockito.mock(ConfigValue.class);
        Mockito.when(cvB.getValue()).thenReturn(null);

        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("a", cvA);
        delegate.put("b", cvB);

        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // ----- act -----------------------------------------------------------
        Set<Map.Entry<String, String>> entrySetFirst = view.entrySet();
        Set<Map.Entry<String, String>> entrySetSecond = view.entrySet(); // should be cached

        // ----- assert ---------------------------------------------------------
        // the same Set instance must be returned on subsequent calls
        assertSame("entrySet should be cached and return the same instance", entrySetFirst, entrySetSecond);

        // size must match the delegate size
        assertEquals("entrySet size must equal delegate size", delegate.size(), entrySetFirst.size());

        // verify that the Set contains the expected key/value pairs
        boolean foundA = false;
        boolean foundB = false;
        for (Map.Entry<String, String> e : entrySetFirst) {
            if ("a".equals(e.getKey())) {
                foundA = true;
                assertEquals("value for key 'a' must be extracted from ConfigValue", "valueA", e.getValue());
            } else if ("b".equals(e.getKey())) {
                foundB = true;
                assertNull("value for key 'b' must be null when ConfigValue.getValue() returns null", e.getValue());
            } else {
                fail("Unexpected key in entrySet: " + e.getKey());
            }

            // entries are immutable – attempting to modify should throw UnsupportedOperationException
            try {
                e.setValue("new");
                fail("SimpleImmutableEntry should not allow setValue()");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }
        assertTrue("entrySet must contain key 'a'", foundA);
        assertTrue("entrySet must contain key 'b'", foundB);
    }
}
