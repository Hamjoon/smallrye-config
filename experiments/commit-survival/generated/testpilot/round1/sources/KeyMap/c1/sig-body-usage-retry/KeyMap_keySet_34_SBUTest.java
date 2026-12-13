package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_SBUTest {

    @Test
    public void testKeySet() {
        // Create a root map and populate it with a simple entry
        KeyMap<Object> root = new KeyMap<>();
        root.putValue("rootKey", "rootValue");

        // Create a child map with a normal dot‑separated key
        KeyMap<Object> child = new KeyMap<>();
        child.putValue("leaf", "leafValue");
        // Attach the child map under the key "parent"
        root.put("parent", child);

        // Create another child map that uses bracket notation
        KeyMap<Object> bracketChild = new KeyMap<>();
        bracketChild.putValue("[0]", "first");
        bracketChild.putValue("]end", "last");
        // Attach it under the key "list"
        root.put("list", bracketChild);

        // Expected keys:
        // - "rootKey" (root value)
        // - "parent.leaf" (normal concatenation)
        // - "list[0]" (bracket key, no dot)
        // - "list]end" (bracket key that starts with ']', no dot)
        Set<String> expected = new HashSet<>();
        expected.add("rootKey");
        expected.add("parent.leaf");
        expected.add("list[0]");
        expected.add("list]end");

        Set<String> actual = root.keySet();

        // Verify that the returned set contains exactly the expected keys,
        // regardless of order.
        assertThat(actual, Matchers.containsInAnyOrder(expected.toArray()));
    }
}
