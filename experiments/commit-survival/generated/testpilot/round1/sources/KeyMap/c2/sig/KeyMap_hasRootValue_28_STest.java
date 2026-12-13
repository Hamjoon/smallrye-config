package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 */
public class KeyMap_hasRootValue_28_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap and populate it with a few keys
        KeyMap keyMap = new KeyMap();

        // Simple root key
        keyMap.put("root", "rootValue");
        // Nested key under "root"
        keyMap.put("root.nested", "nestedValue");
        // Independent top‑level key
        keyMap.put("independent", "independentValue");

        // 1. The map should report a root value for the exact key we inserted.
        List<String> rootPath = Collections.singletonList("root");
        assertTrue("hasRootValue should be true for existing root key", keyMap.hasRootValue(rootPath));

        // 2. The map should also report a root value for a nested key that has its own value.
        List<String> nestedPath = Arrays.asList("root", "nested");
        assertTrue("hasRootValue should be true for existing nested key with a value", keyMap.hasRootValue(nestedPath));

        // 3. A path that does not exist must return false.
        List<String> missingPath = Arrays.asList("root", "missing");
        assertFalse("hasRootValue should be false for a non‑existent key", keyMap.hasRootValue(missingPath));

        // 4. A path that exists only as a parent (i.e., has children but no value) should return false.
        // In this test we create such a situation by adding a child without a value for its parent.
        keyMap.put("parent.child", "childValue");
        // The parent "parent" has no value of its own.
        List<String> parentPath = Collections.singletonList("parent");
        assertFalse("hasRootValue should be false for a parent key without its own value", keyMap.hasRootValue(parentPath));

        // 5. An empty iterable should never be considered a root value.
        List<String> emptyPath = Collections.emptyList();
        assertFalse("hasRootValue should be false for an empty iterable", keyMap.hasRootValue(emptyPath));
    }
}
