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
 *   <li>Calling {@code findOrAdd} with a non‑empty iterable creates a sub‑map.</li>
 *   <li>Subsequent calls with the same iterable return the *same* sub‑map instance.</li>
 *   <li>Different iterables produce different sub‑maps.</li>
 *   <li>Calling {@code findOrAdd} with an empty iterable returns the original map.</li>
 * </ul>
 */
public class KeyMap_findOrAdd_21_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap that will hold the hierarchy.
        KeyMap<Object> root = new KeyMap<>();

        // 1. Non‑empty path creates a sub‑map.
        List<String> pathA_B = Arrays.asList("a", "b");
        KeyMap<Object> subMapAB = root.findOrAdd(pathA_B);
        assertNotNull("Sub‑map for path [a, b] should not be null", subMapAB);

        // 2. Re‑using the same path returns the *same* instance.
        KeyMap<Object> subMapABAgain = root.findOrAdd(pathA_B);
        assertSame("Repeated call with the same path must return the same sub‑map instance",
                subMapAB, subMapABAgain);

        // 3. A different path yields a different sub‑map.
        List<String> pathA_C = Arrays.asList("a", "c");
        KeyMap<Object> subMapAC = root.findOrAdd(pathA_C);
        assertNotNull("Sub‑map for path [a, c] should not be null", subMapAC);
        assertNotSame("Different paths must produce different sub‑maps", subMapAB, subMapAC);

        // 4. Empty iterable should return the original map (no navigation).
        KeyMap<Object> emptyPathResult = root.findOrAdd(Collections.emptyList());
        assertSame("Empty iterable must return the original map", root, emptyPathResult);
    }
}
