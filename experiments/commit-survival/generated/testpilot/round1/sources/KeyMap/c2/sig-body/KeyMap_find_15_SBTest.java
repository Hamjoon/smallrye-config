package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Iterator;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#find(Iterator)}.
 */
public class KeyMap_find_15_SBTest {

    @Test
    public void testFind() throws Exception {
        // Build a simple hierarchy:
        // root
        //  └─ "foo" -> nodeFoo
        //          └─ "bar" -> nodeBar
        // root.any -> nodeWildcard
        // nodeWildcard
        //  └─ "baz" -> nodeBaz
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> nodeFoo = new KeyMap<>();
        KeyMap<String> nodeBar = new KeyMap<>();
        KeyMap<String> nodeWildcard = new KeyMap<>();
        KeyMap<String> nodeBaz = new KeyMap<>();

        // Assemble the tree
        root.put("foo", nodeFoo);
        nodeFoo.put("bar", nodeBar);
        nodeWildcard.put("baz", nodeBaz);

        // Inject the wildcard node into the private 'any' field of the root
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(root, nodeWildcard);

        // 1. Empty iterator → should return the map itself
        Iterator<String> emptyIter = Arrays.<String>asList().iterator();
        assertSame("Empty iterator must return the original map", root, root.find(emptyIter));

        // 2. Normal path "foo" → "bar"
        Iterator<String> fooBarIter = Arrays.asList("foo", "bar").iterator();
        assertSame("Path foo->bar must resolve to nodeBar", nodeBar, root.find(fooBarIter));

        // 3. Missing segment "foo" → "missing" → should return null
        Iterator<String> missingIter = Arrays.asList("foo", "missing").iterator();
        assertNull("Missing segment should result in null", root.find(missingIter));

        // 4. Empty segment (i.e. a zero‑length string) → should return null immediately
        Iterator<String> emptySegmentIter = Arrays.asList("").iterator();
        assertNull("Empty segment must cause find to return null", root.find(emptySegmentIter));

        // 5. Wild‑card segment "*" followed by a known child "baz"
        Iterator<String> wildcardIter = Arrays.asList("*", "baz").iterator();
        assertSame("Wildcard should resolve to nodeBaz via the any node", nodeBaz, root.find(wildcardIter));

        // 6. Wild‑card segment "*" followed by an unknown child → should return null
        Iterator<String> wildcardUnknownIter = Arrays.asList("*", "unknown").iterator();
        assertNull("Wildcard with unknown child must return null", root.find(wildcardUnknownIter));
    }
}
