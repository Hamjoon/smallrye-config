package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

public class KeyMap_keySet_34_SBTest {

    @Test
    public void testKeySet() {
        // Create the root map and add a simple leaf entry
        KeyMap<Object> root = new KeyMap<>();
        root.put("rootKey", "rootValue");

        // Create a child map with its own leaf entry
        KeyMap<Object> child = new KeyMap<>();
        child.put("childKey", "childValue");

        // Attach the child map to the root under the key "parent"
        root.put("parent", child);

        // Expected keys:
        // - "rootKey" because it has a root value in the top‑level map
        // - "parent.childKey" because the child map contributes its leaf key,
        //   combined with the parent key using a dot separator
        Set<String> expected = new HashSet<>();
        expected.add("rootKey");
        expected.add("parent.childKey");

        // Invoke the method under test
        Set<String> actual = root.keySet();

        // Verify that the returned set matches the expectation
        assertEquals("The keySet should contain both the top‑level key and the combined nested key",
                     expected, actual);
    }
}
