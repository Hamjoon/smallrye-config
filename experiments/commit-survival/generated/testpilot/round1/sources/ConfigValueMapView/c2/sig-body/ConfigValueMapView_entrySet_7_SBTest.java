package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class ConfigValueMapView_entrySet_7_SBTest {

    @Test
    public void testEntrySet() {
        // ----- arrange -------------------------------------------------------
        // Create a delegate map containing mocked ConfigValue objects.
        Map<String, ConfigValue> delegate = new HashMap<>();

        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");

        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv2.getValue()).thenReturn(null); // test null handling

        delegate.put("key1", cv1);
        delegate.put("key2", cv2);

        // ConfigValueMapView lives in the same package, so we can use its constructor.
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // ----- act -----------------------------------------------------------
        Set<Map.Entry<String, String>> entrySetFirst = view.entrySet();
        Set<Map.Entry<String, String>> entrySetSecond = view.entrySet(); // should be cached

        // ----- assert --------------------------------------------------------
        // The entrySet should be cached – both calls return the same instance.
        assertSame("entrySet should be cached and return the same instance",
                entrySetFirst, entrySetSecond);

        // Size must match the underlying delegate size.
        assertEquals("entrySet size should match delegate size",
                delegate.size(), entrySetFirst.size());

        // Collect entries into a map for easy verification of contents.
        Map<String, String> collected = new HashMap<>();
        for (Map.Entry<String, String> e : entrySetFirst) {
            collected.put(e.getKey(), e.getValue());
        }

        assertThat(collected, Matchers.aMapWithSize(2));
        assertEquals("value1", collected.get("key1"));
        assertNull(collected.get("key2")); // null value is correctly propagated

        // Verify that the entries are immutable (SimpleImmutableEntry behavior).
        Map.Entry<String, String> anyEntry = entrySetFirst.iterator().next();
        try {
            anyEntry.setValue("new");
            fail("SimpleImmutableEntry should throw UnsupportedOperationException on setValue");
        } catch (UnsupportedOperationException expected) {
            // expected – entry is immutable
        }
    }
}
