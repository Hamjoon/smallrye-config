package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First call – creates the hierarchy a -> b
        KeyMap<String> a_b = root.findOrAdd("a", "b");
        assertNotNull("findOrAdd should never return null", a_b);

        // Second call with the same keys – should return the *same* instance (no new nodes)
        KeyMap<String> a_b_again = root.findOrAdd("a", "b");
        assertSame("Repeated findOrAdd with identical keys must return the same node",
                a_b, a_b_again);

        // The intermediate node for "a" must also be the same when accessed via a different path
        KeyMap<String> a_node = root.findOrAdd("a");
        assertNotNull(a_node);
        // The child obtained from the intermediate node must be the same as the one obtained directly
        KeyMap<String> b_from_a = a_node.findOrAdd("b");
        assertSame("Child node obtained via intermediate parent must be identical",
                a_b, b_from_a);

        // Adding a further level should also work and be consistent
        KeyMap<String> a_b_c = root.findOrAdd("a", "b", "c");
        assertNotNull(a_b_c);
        // The same node must be reachable from the previously obtained a_b map
        KeyMap<String> c_from_a_b = a_b.findOrAdd("c");
        assertSame("Deeply nested node must be identical regardless of entry point",
                a_b_c, c_from_a_b);

        // Verify that calling findOrAdd with an empty key array returns the original map
        KeyMap<String> emptyCall = root.findOrAdd();
        assertSame("Calling findOrAdd with no keys should return the map itself",
                root, emptyCall);
    }
}
