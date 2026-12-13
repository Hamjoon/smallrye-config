package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

public class KeyMap_keySet_34_SBTest {

    @Test
    public void testKeySet() {
        // Create the root map and add a simple leaf entry.
        // The stubbed KeyMap API only accepts another KeyMap as a value,
        // so we use an empty KeyMap as a placeholder for leaf values.
        KeyMap<Object> root = new KeyMap<>();
        root.put("rootKey", new KeyMap<>());

        // Create a child map with its own leaf entry (also an empty KeyMap placeholder).
        KeyMap<Object> child = new KeyMap<>();
        child.put("childKey", new KeyMap<>());

        // Attach the child map to the root under the key "parent".
        root.put("parent", child);

        // Expected keys:
        // - "rootKey" because it exists at the top level.
        // - "parent.childKey" because the child map contributes its leaf key,
        //   combined with the parent key using a dot separator.
        Set<String> expected = new HashSet<>();
        expected.add("rootKey");
        expected.add("parent.childKey");

        // Invoke the method under test.
        Set<String> actual = root.keySet();

        // Verify that the returned set matches the expectation.
        assertEquals(
                "The keySet should contain both the top‑level key and the combined nested key",
                expected,
                actual);
    }
}
