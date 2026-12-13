package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Fixed test for {@link KeyMap#findOrAdd(String...)}.
 *
 * The original test attempted to use {@code childMap.put("myKey", "myValue")}
 * directly, but in the current {@code KeyMap} implementation the {@code put}
 * method expects a key of type {@code KeyMap<V>}, not a {@code String}.
 * To keep the test focused on the behaviour of {@code findOrAdd} we cast the
 * {@code KeyMap} to a regular {@code Map<String, V>} when inserting and
 * retrieving values. This works because {@code KeyMap} implements {@code Map}
 * and the cast is safe for the purpose of the test.
 */
public class KeyMap_findOrAdd_22_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // 1. findOrAdd with a non‑empty key path should create a nested map
        KeyMap<String> childMap = root.findOrAdd("level1", "level2");
        assertNotNull("The child map returned by findOrAdd must not be null", childMap);

        // 2. Subsequent calls with the same key path must return the same instance
        KeyMap<String> sameChildMap = root.findOrAdd("level1", "level2");
        assertSame("Repeated findOrAdd with identical keys should return the same map instance",
                childMap, sameChildMap);

        // 3. Adding a value to the child map should be visible through the root map
        // Cast to a regular Map<String, String> to use String keys.
        ((Map<String, String>) childMap).put("myKey", "myValue");
        assertEquals("Value stored in the nested map must be retrievable",
                "myValue", ((Map<String, String>) root.findOrAdd("level1", "level2")).get("myKey"));

        // 4. A different key path must yield a different nested map
        KeyMap<String> otherChildMap = root.findOrAdd("otherLevel");
        assertNotSame("Different key paths must produce distinct map instances",
                childMap, otherChildMap);
        assertTrue("The new child map should initially be empty", otherChildMap.isEmpty());

        // 5. Calling findOrAdd with no keys should return the root map itself
        KeyMap<String> rootReturned = root.findOrAdd();
        assertSame("Calling findOrAdd with no arguments must return the original map",
                root, rootReturned);
    }
}
