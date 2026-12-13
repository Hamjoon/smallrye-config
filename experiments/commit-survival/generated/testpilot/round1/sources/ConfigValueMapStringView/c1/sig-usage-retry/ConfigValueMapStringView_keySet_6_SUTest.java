package io.smallrye.config;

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
        // Prepare a backing map with simple String values (the view expects Map<String,String>)
        Map<String, String> backing = new HashMap<>();
        backing.put("key1", "value1");
        backing.put("key2", "value2");

        // Create the view under test.
        // The constructor signature is (Map<String,String> map, String prefix, int ordinal).
        // For this test we don't need a prefix or a specific ordinal, so we pass an empty
        // prefix and a default ordinal of 0.
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing, "", 0);

        // Retrieve the key set from the view
        Set<String> keySet = view.keySet();

        // Verify that the key set contains exactly the keys we put in the backing map
        assertThat(keySet, Matchers.containsInAnyOrder("key1", "key2"));

        // Verify that the returned set is equal to the backing map's key set
        assertEquals(backing.keySet(), keySet);
    }
}
