package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterable)}.
 */
public class KeyMap_findOrAdd_21_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map with a generic value type of Object so that we can store any value (e.g., String)
        KeyMap<Object> root = new KeyMap<>();

        // First path – should create a new nested map
        List<String> path = Arrays.asList("section", "subsection");
        KeyMap<Object> first = root.findOrAdd(path);
        assertNotNull("The map returned for a new path must not be null", first);

        // Store a value in the nested map
        first.put("myKey", "myValue");

        // Request the same path again – should return the *same* instance
        KeyMap<Object> second = root.findOrAdd(path);
        assertSame("Calling findOrAdd with the same path must return the same instance", first, second);
        assertEquals("The value stored in the nested map must be retrievable", "myValue", second.get("myKey"));

        // A different (shorter) path must yield a different map
        KeyMap<Object> other = root.findOrAdd(Collections.singletonList("section"));
        assertNotSame("A different path must produce a different map instance", first, other);
        // The shorter map must not contain the key that belongs to the deeper map
        assertNull("The shorter map must not contain keys from the deeper map", other.get("myKey"));

        // An empty iterable should return the root itself (convention of KeyMap)
        KeyMap<Object> rootAgain = root.findOrAdd(Collections.emptyList());
        assertSame("An empty path should return the original map", root, rootAgain);
    }
}
