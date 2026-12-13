package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#size()}.
 */
public class ConfigValueMapStringView_size_1_STest {

    @Test
    public void testSize() {
        // Prepare a backing map with two entries (String → String)
        Map<String, String> backing = new HashMap<>();
        backing.put("first", "value1");
        backing.put("second", "value2");

        // The constructor of ConfigValueMapStringView expects:
        //   - the backing map (Map<String,String>)
        //   - a prefix (String) – use an empty prefix for this test
        //   - an ordinal (int) – the ordinal is not relevant for size, use 0
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing, "", 0);
        assertEquals("Size should reflect the number of entries in the backing map", 2, view.size());

        // Verify that an empty backing map yields size 0
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(Collections.emptyMap(), "", 0);
        assertEquals("Size of an empty view should be 0", 0, emptyView.size());
    }
}
