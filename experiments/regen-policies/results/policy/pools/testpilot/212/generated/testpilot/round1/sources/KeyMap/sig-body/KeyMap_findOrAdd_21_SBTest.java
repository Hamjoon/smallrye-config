package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterable)}.
 */
public class KeyMap_findOrAdd_21_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance (the generic type is irrelevant for this test)
        KeyMap<Object> root = new KeyMap<>();

        // 1. Empty iterable should return the same instance (the root itself)
        KeyMap<Object> emptyResult = root.findOrAdd(Collections.emptyList());
        assertSame("findOrAdd with an empty iterable must return the original map", root, emptyResult);

        // 2. Adding a new path creates a distinct sub‑map
        List<String> path = Arrays.asList("first", "second", "third");
        KeyMap<Object> subMap = root.findOrAdd(path);
        assertNotNull("Sub‑map returned for a non‑empty path must not be null", subMap);
        assertNotSame("Sub‑map must be a different instance from the root", root, subMap);

        // 3. Re‑adding the same path must return the *same* sub‑map instance (no duplication)
        KeyMap<Object> subMapAgain = root.findOrAdd(path);
        assertSame("Repeated findOrAdd with the same path must return the same sub‑map instance", subMap, subMapAgain);

        // 4. A prefix of the original path should yield a different map that is an ancestor of the full path
        List<String> prefix = Arrays.asList("first", "second");
        KeyMap<Object> prefixMap = root.findOrAdd(prefix);
        assertNotNull("Prefix sub‑map must not be null", prefixMap);
        assertNotSame("Prefix sub‑map must be a different instance from the full path sub‑map", subMap, prefixMap);
        // The full path map should be reachable from the prefix map via the remaining key
        KeyMap<Object> fromPrefix = prefixMap.findOrAdd(Collections.singletonList("third"));
        assertSame("Navigating from the prefix map with the remaining key must reach the original full‑path map",
                subMap, fromPrefix);
    }
}
