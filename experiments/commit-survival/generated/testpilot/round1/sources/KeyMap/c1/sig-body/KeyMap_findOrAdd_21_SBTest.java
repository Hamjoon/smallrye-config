package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterable)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>Calling {@code findOrAdd} with an empty {@code Iterable} returns the same map instance.</li>
 *   <li>Calling {@code findOrAdd} with a non‑empty path creates a new sub‑map.</li>
 *   <li>Subsequent calls with the identical path return the exact same sub‑map instance (i.e. the method is idempotent).</li>
 *   <li>Different paths produce distinct sub‑maps.</li>
 * </ul>
 */
public class KeyMap_findOrAdd_21_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map.
        KeyMap<String> root = new KeyMap<>();

        // 1. Empty iterable should return the root itself.
        KeyMap<String> emptyResult = root.findOrAdd(Collections.emptyList());
        assertSame("Empty iterable must return the same map instance", root, emptyResult);

        // 2. Add a new path ["a", "b"].
        List<String> pathAB = Arrays.asList("a", "b");
        KeyMap<String> subMapAB = root.findOrAdd(pathAB);
        assertNotNull("Sub‑map for path [a, b] must not be null", subMapAB);
        assertNotSame("Sub‑map must be a different instance from the root", root, subMapAB);

        // 3. Re‑invoke with the same path – should return the exact same sub‑map instance.
        KeyMap<String> subMapABAgain = root.findOrAdd(pathAB);
        assertSame("Repeated call with identical path must return the same sub‑map instance",
                subMapAB, subMapABAgain);

        // 4. A different path ["a", "c"] must yield a distinct sub‑map.
        List<String> pathAC = Arrays.asList("a", "c");
        KeyMap<String> subMapAC = root.findOrAdd(pathAC);
        assertNotNull("Sub‑map for path [a, c] must not be null", subMapAC);
        assertNotSame("Different path must produce a different sub‑map instance", subMapAB, subMapAC);

        // 5. Verify that the hierarchy is correctly built:
        //    The node for "a" should be shared between the two paths.
        KeyMap<String> nodeAFromAB = root.findOrAdd(Collections.singletonList("a"));
        KeyMap<String> nodeAFromAC = root.findOrAdd(Collections.singletonList("a"));
        assertSame("The intermediate node for key 'a' must be shared", nodeAFromAB, nodeAFromAC);
        //    Its children must be the previously created sub‑maps.
        assertSame("Child 'b' under 'a' must be the previously created sub‑map",
                subMapAB, nodeAFromAB.findOrAdd(Collections.singletonList("b")));
        assertSame("Child 'c' under 'a' must be the previously created sub‑map",
                subMapAC, nodeAFromAC.findOrAdd(Collections.singletonList("c")));
    }
}
