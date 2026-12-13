package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#keySet()}.
 */
public class ConfigValueMapStringView_keySet_6_SUTest {

    @Test
    public void testKeySet() {
        // ----- arrange -------------------------------------------------------
        // Create a backing map of String values (the view expects Map<String,String>)
        Map<String, String> backingMap = new HashMap<>();

        // Populate the backing map
        backingMap.put("a", "valueA");
        backingMap.put("b", "valueB");

        // Create the view that presents the values as Strings.
        // The constructor requires a prefix (empty) and an ordinal (0) for this test.
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap, "", 0);

        // ----- act -----------------------------------------------------------
        Set<String> keySet = view.keySet();

        // ----- assert --------------------------------------------------------
        // The key set must contain exactly the keys we put in the backing map
        assertThat(keySet, Matchers.containsInAnyOrder("a", "b"));
        assertEquals(2, keySet.size());

        // The key set should be a live view – changes to the backing map are reflected
        backingMap.remove("a");
        assertFalse(keySet.contains("a"));
        assertTrue(keySet.contains("b"));
        assertEquals(1, keySet.size());

        // Adding a new entry to the backing map must also be visible through the key set
        backingMap.put("c", "valueC");
        assertTrue(keySet.contains("c"));
        assertEquals(2, keySet.size());
    }
}
