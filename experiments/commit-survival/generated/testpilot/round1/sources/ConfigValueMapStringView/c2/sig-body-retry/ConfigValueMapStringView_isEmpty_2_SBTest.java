package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ConfigValueMapStringView_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Case 1: delegate map is empty → isEmpty() should return true
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(
                Collections.emptyMap(),   // the underlying map of String→String
                "",                        // prefix (not relevant for this test)
                0);                        // ordinal (not relevant for this test)
        assertTrue("Expected isEmpty() to be true for an empty delegate map", emptyView.isEmpty());

        // Case 2: delegate map contains at least one entry → isEmpty() should return false
        Map<String, String> delegate = new HashMap<>();
        delegate.put("someKey", "someValue");
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(
                delegate,
                "",   // prefix
                0);   // ordinal
        assertFalse("Expected isEmpty() to be false for a non‑empty delegate map", nonEmptyView.isEmpty());
    }
}
