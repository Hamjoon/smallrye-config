package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link KeyMap#find(NameIterator, StringBuilder)}.
 */
public class KeyMap_find_14_SBTest {

    /**
     * Simple {@link KeyMap.NameIterator} implementation that iterates over dot‑separated
     * name segments.
     */
    private static class SimpleNameIterator implements KeyMap.NameIterator {
        private final List<String> segments;
        private int index = 0;

        SimpleNameIterator(String name) {
            // keep empty segments (e.g. "a..b") – split with -1 limit
            this.segments = Arrays.asList(name.split("\\.", -1));
        }

        @Override
        public boolean hasNext() {
            return index < segments.size();
        }

        @Override
        public StringBuilder getNextSegment(StringBuilder sb) {
            sb.append(segments.get(index));
            return sb;
        }

        @Override
        public void next() {
            index++;
        }
    }

    @Test
    public void testFind() {
        // Build a hierarchy: root -> "foo" -> "bar"
        KeyMap<String> leaf = new KeyMap<>();
        KeyMap<String> fooMap = new KeyMap<>();
        fooMap.put("bar", leaf);
        KeyMap<String> root = new KeyMap<>();
        root.put("foo", fooMap);

        // 1. Successful lookup: "foo.bar" should return the leaf map
        KeyMap.NameIterator itSuccess = new SimpleNameIterator("foo.bar");
        KeyMap<String> resultSuccess = root.find(itSuccess, new StringBuilder());
        assertSame("Expected leaf map for existing path", leaf, resultSuccess);

        // 2. Missing segment: "foo.baz" should return null
        KeyMap.NameIterator itMissing = new SimpleNameIterator("foo.baz");
        KeyMap<String> resultMissing = root.find(itMissing, new StringBuilder());
        assertNull("Expected null for non‑existent segment", resultMissing);

        // 3. Empty segment (e.g. double dot): "foo..bar" should return null
        KeyMap.NameIterator itEmpty = new SimpleNameIterator("foo..bar");
        KeyMap<String> resultEmpty = root.find(itEmpty, new StringBuilder());
        assertNull("Expected null when an empty segment is encountered", resultEmpty);
    }
}
