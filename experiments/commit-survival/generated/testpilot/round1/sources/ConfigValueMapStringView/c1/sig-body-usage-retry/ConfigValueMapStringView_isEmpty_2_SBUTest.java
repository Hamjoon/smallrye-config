package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test the {@link ConfigValueMapStringView#isEmpty()} method.
 *
 * The original test attempted to use a constructor that does not exist.
 * {@code ConfigValueMapStringView} expects a {@code Map<String,String>},
 * a prefix and an ordinal. This test supplies those arguments and
 * verifies the behaviour of {@code isEmpty()}.
 */
public class ConfigValueMapStringView_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty delegate map and verify that isEmpty() reports true
        Map<String, String> emptyDelegate = new HashMap<>();
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyDelegate, "", 0);
        assertTrue("View should be empty when delegate map is empty", emptyView.isEmpty());

        // Add an entry to the delegate and verify that isEmpty() reports false
        emptyDelegate.put("someKey", "someValue");
        assertFalse("View should not be empty after adding an entry to the delegate map", emptyView.isEmpty());
    }
}
