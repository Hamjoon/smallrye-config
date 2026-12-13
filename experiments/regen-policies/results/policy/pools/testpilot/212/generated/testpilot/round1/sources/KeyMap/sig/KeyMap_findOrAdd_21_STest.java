package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterable)}.
 */
public class KeyMap_findOrAdd_21_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map with a generic value type (String is arbitrary here)
        KeyMap<String> root = new KeyMap<>();

        // First insertion – creates the hierarchy foo -> bar
        KeyMap<String> nodeFooBar = root.findOrAdd(Arrays.asList("foo", "bar"));
        assertNotNull("The node for path [foo, bar] should not be null", nodeFooBar);

        // Re‑lookup the same path – should return the *same* instance (no new nodes created)
        KeyMap<String> nodeFooBarAgain = root.findOrAdd(Arrays.asList("foo", "bar"));
        assertSame("Repeated lookup of the same path must return the same instance",
                nodeFooBar, nodeFooBarAgain);

        // Insert a different branch – foo -> baz – must be a distinct node
        KeyMap<String> nodeFooBaz = root.findOrAdd(Arrays.asList("foo", "baz"));
        assertNotNull("The node for path [foo, baz] should not be null", nodeFooBaz);
        assertNotSame("Different paths must yield different node instances",
                nodeFooBar, nodeFooBaz);

        // An empty iterable should return the root map itself (no navigation)
        KeyMap<String> rootAgain = root.findOrAdd(Collections.emptyList());
        assertSame("Empty path must return the original map instance", root, rootAgain);
    }
}
