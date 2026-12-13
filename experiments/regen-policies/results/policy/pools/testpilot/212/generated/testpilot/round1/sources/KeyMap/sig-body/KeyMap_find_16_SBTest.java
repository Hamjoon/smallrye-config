package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.Iterator;

/**
 * Tests the {@code KeyMap#find(Iterable<String>)} method.
 * The test verifies that the {@code Iterable} version correctly delegates to the
 * {@code Iterator} version and that all elements of the iterable are passed
 * unchanged to the iterator‑based implementation.
 */
public class KeyMap_find_16_SBTest {

    /**
     * A concrete subclass of {@link KeyMap} that overrides the {@code find(Iterator)}
     * method so we can capture the iterator contents without invoking the real traversal
     * logic.
     *
     * @param <V> the value type
     */
    private static class CapturingKeyMap<V> extends KeyMap<V> {
        /** Holds the elements received from the iterator passed to {@code find(Iterator)}. */
        final List<String> captured = new java.util.ArrayList<>();

        @Override
        public KeyMap<V> find(Iterator<String> it) {
            // Record every element the iterator yields.
            it.forEachRemaining(captured::add);
            // Return this instance so the caller can receive a non‑null result.
            return this;
        }
    }

    @Test
    public void testFind() {
        // Prepare a KeyMap instance that records the iterator contents.
        CapturingKeyMap<String> map = new CapturingKeyMap<>();

        // Define a non‑empty iterable of path segments.
        List<String> path = Arrays.asList("first", "second", "third");

        // Invoke the method under test.
        KeyMap<String> result = map.find(path);

        // Verify that the method returns the same instance (our overridden implementation).
        assertSame("find(Iterable) should return the result of find(Iterator)", map, result);

        // Verify that the iterator received by find(Iterator) contained exactly the same elements.
        assertEquals("The iterator should have been fed with all elements of the iterable",
                path, map.captured);

        // Also verify behaviour with an empty iterable.
        map.captured.clear();
        List<String> emptyPath = Arrays.asList();
        KeyMap<String> emptyResult = map.find(emptyPath);
        assertSame("Empty iterable should still return the same instance", map, emptyResult);
        assertTrue("Captured list should be empty for an empty iterable", map.captured.isEmpty());
    }
}
