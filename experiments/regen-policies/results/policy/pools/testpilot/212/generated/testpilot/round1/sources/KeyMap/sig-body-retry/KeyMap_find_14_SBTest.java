package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link KeyMap#find(NameIterator, StringBuilder)}.
 */
public class KeyMap_find_14_SBTest {

    /**
     * Simple {@link KeyMap.NameIterator} implementation that iterates over a fixed array of
     * name segments. It mimics the contract used by {@link KeyMap#find}.
     */
    private static class SimpleNameIterator implements KeyMap.NameIterator {
        private final String[] segments;
        private int index = 0;

        SimpleNameIterator(String... segments) {
            this.segments = segments;
        }

        @Override
        public boolean hasNext() {
            return index < segments.length;
        }

        @Override
        public StringBuilder getNextSegment(StringBuilder sb) {
            sb.setLength(0);
            sb.append(segments[index]);
            return sb;
        }

        @Override
        public void next() {
            index++;
        }
    }

    /**
     * Helper that injects a child {@link KeyMap} into a parent using reflection.
     * The actual {@code KeyMap} implementation stores its children in a private
     * {@code Map<String, KeyMap<V>>} field (named {@code children}). This method
     * makes the test independent of the exact field name by trying the known
     * possibilities.
     */
    @SuppressWarnings("unchecked")
    private static <V> void addChild(KeyMap<V> parent, String segment, KeyMap<V> child) throws Exception {
        // The field name used in SmallRye Config's KeyMap is "children".
        // If the implementation changes, we fall back to trying "map".
        Field f;
        try {
            f = KeyMap.class.getDeclaredField("children");
        } catch (NoSuchFieldException e) {
            f = KeyMap.class.getDeclaredField("map");
        }
        f.setAccessible(true);
        Map<String, KeyMap<V>> map = (Map<String, KeyMap<V>>) f.get(parent);
        if (map == null) {
            map = new HashMap<>();
            f.set(parent, map);
        }
        map.put(segment, child);
    }

    @Test
    public void testFind() throws Exception {
        // Build a three‑level map: root -> "a" -> childA -> "b" -> childB
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> childA = new KeyMap<>();
        KeyMap<String> childB = new KeyMap<>();

        // Wire the hierarchy using reflection (the public API does not expose it)
        addChild(root, "a", childA);
        addChild(childA, "b", childB);

        // Name iterator that will supply the segments "a" and "b"
        SimpleNameIterator iterator = new SimpleNameIterator("a", "b");
        StringBuilder sb = new StringBuilder();

        // Execute the method under test
        KeyMap<String> result = root.find(iterator, sb);

        // Verify that the recursion reached the deepest map (childB)
        assertSame("The find method should return the deepest matching KeyMap", childB, result);

        // Verify that the iterator was fully consumed (two calls to next())
        assertFalse("Iterator should be exhausted after find()", iterator.hasNext());
    }
}
