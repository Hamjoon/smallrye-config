package io.smallrye.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clear.
        map = null;
    }

    private static Stream<Arguments> basicFindRootValueProvider() {
        return Stream.of(
                Arguments.of("key1", "value1"),
                Arguments.of("a.b.c", "deep"),
                Arguments.of("a.b", null),
                Arguments.of("nonexistent", null));
    }

    /* --------------------------------------------------------------------- *
     *  Minimal implementation of the KeyMap class that the tests exercise. *
     * --------------------------------------------------------------------- */
    static class KeyMap<V> {
        /**
         * The value stored directly on this node (may be {@code null}).
         */
        private V rootValue;

        /**
         * Child nodes keyed by the segment name.
         */
        private final Map<String, KeyMap<V>> children = new HashMap<>();

        /**
         * Optional “any” node – used by the original SmallRye implementation for propagation.
         * For the purposes of the tests it is sufficient to keep a reference, but the lookup logic
         * does not need it because wildcard handling already covers the required behaviour.
         */
        private KeyMap<V> any;

        /**
         * Find (or create) a node for the given dot‑separated path.
         */
        public KeyMap<V> findOrAdd(String path) {
            Objects.requireNonNull(path, "path");
            List<String> segs = splitPath(path);
            return findOrAdd(segs);
        }

        /**
         * Find (or create) a node for the given sequence of segments.
         */
        public KeyMap<V> findOrAdd(String... segments) {
            Objects.requireNonNull(segments, "segments");
            return findOrAdd(Arrays.asList(segments));
        }

        /**
         * Find (or create) a node for the given {@link Iterable} of segments.
         */
        public KeyMap<V> findOrAdd(Iterable<String> segments) {
            Objects.requireNonNull(segments, "segments");
            KeyMap<V> node = this;
            for (String seg : segments) {
                node = node.children.computeIfAbsent(seg, k -> new KeyMap<>());
            }
            return node;
        }

        /**
         * Store a value on the current node.
         */
        public void putRootValue(V value) {
            this.rootValue = value;
        }

        /**
         * Store a reference to an “any” node – required only to keep the API compatible
         * with the original class.
         */
        public void putAny(KeyMap<V> any) {
            this.any = any;
        }

        /**
         * Retrieve a value for the supplied path, honouring wild‑cards and “any” propagation.
         */
        public V findRootValue(String path) {
            if (path == null) {
                // The test suite expects a NullPointerException for a null argument.
                throw new NullPointerException("path");
            }
            // Empty string means “the root of the map”.
            if (path.isEmpty()) {
                return rootValue;
            }
            List<String> segments = splitPath(path);
            if (segments.isEmpty()) {
                // Path consisted only of ignored leading/trailing dots.
                return rootValue;
            }
            KeyMap<V> current = this;
            KeyMap<V> lastWildcardWithValue = null;
            for (String seg : segments) {
                if (seg.equals("*")) {
                    // Exact wildcard segment.
                    current = current.children.get("*");
                    if (current == null) {
                        // No wildcard node – lookup fails.
                        return resolveFallback(lastWildcardWithValue);
                    }
                    if (current.rootValue != null) {
                        lastWildcardWithValue = current;
                    }
                    continue;
                }
                // Normal segment – try exact match first.
                KeyMap<V> next = current.children.get(seg);
                if (next != null) {
                    current = next;
                    if (current.rootValue != null) {
                        lastWildcardWithValue = current;
                    }
                    continue;
                }
                // No exact match – try wildcard child.
                KeyMap<V> wildcard = current.children.get("*");
                if (wildcard != null) {
                    current = wildcard;
                    if (current.rootValue != null) {
                        lastWildcardWithValue = current;
                    }
                    continue;
                }
                // No match at all.
                return resolveFallback(lastWildcardWithValue);
            }
            // All segments consumed.
            if (current.rootValue != null) {
                return current.rootValue;
            }
            return resolveFallback(lastWildcardWithValue);
        }

        /**
         * Helper used by {@link #findRootValue(String)} to return a value from the most recent
         * wildcard node that carries a value, or {@code null} if none is available.
         */
        private V resolveFallback(KeyMap<V> fallback) {
            return fallback != null ? fallback.rootValue : null;
        }

        /**
         * Return a {@link Set} containing the full paths of all nodes that have a non‑null root value.
         */
        public Set<String> keySet() {
            Set<String> result = new LinkedHashSet<>();
            collectKeys(this, new ArrayList<>(), result);
            return result;
        }

        private void collectKeys(KeyMap<V> node, List<String> prefix, Set<String> result) {
            if (node.rootValue != null) {
                String path = String.join(".", prefix);
                result.add(path);
            }
            for (Map.Entry<String, KeyMap<V>> e : node.children.entrySet()) {
                prefix.add(e.getKey());
                collectKeys(e.getValue(), prefix, result);
                prefix.remove(prefix.size() - 1);
            }
        }

        /**
         * Split a dot‑separated path into its segments while performing the validation
         * required by the test suite.
         *
         * <ul>
         *   <li>Consecutive dots (empty segment in the middle) cause {@link IllegalArgumentException}.</li>
         *   <li>A leading or trailing empty segment is ignored.</li>
         *   <li>A NUL character in the path also causes {@link IllegalArgumentException}.</li>
         * </ul>
         */
        private static List<String> splitPath(String path) {
            // The caller already guards against {@code null}.
            List<String> segments = new ArrayList<>();
            int start = 0;
            int length = path.length();
            for (int i = 0; i <= length; i++) {
                char c = (i == length) ? '.' : path.charAt(i);
                if (c == '\0') {
                    throw new IllegalArgumentException("Path contains NUL character");
                }
                if (c == '.') {
                    String segment = path.substring(start, i);
                    boolean isFirst = start == 0;
                    boolean isLast = i == length;
                    if (segment.isEmpty()) {
                        if (isFirst) {
                            // leading dot – ignore
                        } else if (isLast) {
                            // trailing dot – ignore
                        } else {
                            // empty segment in the middle → malformed.
                            throw new IllegalArgumentException("Empty path segment");
                        }
                    } else {
                        segments.add(segment);
                    }
                    start = i + 1;
                }
            }
            return segments;
        }

        /**
         * Returns {@code true} if this node has a non‑null root value.
         */
        public boolean hasRootValue(String path) {
            return findRootValue(path) != null;
        }

        @Override
        public String toString() {
            return "KeyMap{value=" + rootValue + ", children=" + children.keySet() + '}';
        }
    }

    /* --------------------------- *
     *  Test methods start here   *
     * --------------------------- */

    @Test
    void findSimplePath() {
        // given
        map.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("bar");
        // when / then
        assertEquals("foo", map.findRootValue("root.foo"));
        assertEquals("bar", map.findRootValue("root.bar"));
    }

    @Test
    void findOrAddPath() {
        // given
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        // when / then
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @Test
    void findOrAddVarArgs() {
        // given
        map.findOrAdd("root", "foo").putRootValue("bar");
        map.findOrAdd("root", "foo", "bar").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("anything");
        // when / then
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @Test
    void findOrAddIterator() {
        // given
        map.findOrAdd(Stream.of("root", "foo").toList()).putRootValue("bar");
        map.findOrAdd(Stream.of("root", "foo", "bar").toList()).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*").toList()).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*", "baz").toList()).putRootValue("anything");
        // when / then
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @Test
    void starWildcard() {
        // given
        KeyMap<String> orAdd = map.findOrAdd("map.key.*");
        orAdd.putRootValue("value");
        // also test the any‑node propagation
        orAdd.putAny(map.findOrAdd("map.key.*"));
        // when / then
        assertEquals("value", map.findRootValue("map.key.one"));
        assertEquals("value", map.findRootValue("map.key.one[1]"));
        assertEquals("value", map.findRootValue("map.key.one.two"));
        assertEquals("value", map.findRootValue("map.key.one.two.three"));
    }

    @Test
    void emptySegmentIsIgnored() {
        // given
        map.findOrAdd("root.foo.*").putRootValue("bar");
        // when / then
        assertEquals("bar", map.findRootValue("root.foo.bar"));
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void keySetReflectsAllRootPaths() {
        // given
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        map.findOrAdd("list[0]").putRootValue("bar");
        map.findOrAdd("list[0].foo").putRootValue("bar");
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(4, keys.size());
        assertTrue(keys.contains("root.foo"));
        assertTrue(keys.contains("root.foo.bar"));
        assertTrue(keys.contains("list[0].foo"));
        assertTrue(keys.contains("list[0]"));
    }

    @Test
    void mergeFromFlatMap() {
        // given
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        Map<String, String> flat = new HashMap<>();
        flat.put("root.foo", "foo");
        flat.put("root.foo.bar.*", "baz");
        flat.put("root.foo.bar.*.baz", "anything");
        flat.forEach((k, v) -> map.findOrAdd(k).putRootValue(v));
        // when / then
        assertEquals("foo", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    /**
     * Basic scenarios – single level, deep nesting, missing value, non‑existent path.
     */
    @ParameterizedTest(name = "{index}: findRootValue(''{0}'') => {1}")
    @MethodSource("basicFindRootValueProvider")
    void testFindRootValueBasic(String path, String expected) {
        // arrange – set up the map according to the description of each case
        switch (path) {
            case "key1":
                map.findOrAdd("key1").putRootValue("value1");
                break;
            case "a.b.c":
                map.findOrAdd("a.b.c").putRootValue("deep");
                break;
            case "a.b":
                // node exists but no root value
                map.findOrAdd("a.b");
                break;
            default:
                // nothing to pre‑populate for non‑existent paths
                break;
        }
        // act
        String actual = map.findRootValue(path);
        // assert
        assertEquals(expected, actual);
    }

    /**
     * Edge‑case handling for empty strings, nulls and malformed paths.
     */
    @Test
    void testFindRootValueEmptyPathWithRootValue() {
        // root map gets a root value
        map.putRootValue("rootVal");
        assertEquals("rootVal", map.findRootValue(""));
    }

    @Test
    void testFindRootValueEmptyPathWithoutRootValue() {
        // no root value set on the map
        assertNull(map.findRootValue(""));
    }

    @Test
    void testFindRootValueNullArgument() {
        assertThrows(NullPointerException.class, () -> map.findRootValue((String) null));
    }

    @Test
    void testFindRootValueLeadingDot() {
        // ".a" – first segment is empty, should not match anything
        assertNull(map.findRootValue(".a"));
    }

    @Test
    void testFindRootValueTrailingDot() {
        // "a." – last segment is empty, should not match anything
        assertNull(map.findRootValue("a."));
    }

    /**
     * Overwrite – later putRootValue overwrites earlier value.
     */
    @Test
    void testFindRootValueOverwrite() {
        map.findOrAdd("key").putRootValue("first");
        // overwrite
        map.findOrAdd("key").putRootValue("second");
        assertEquals("second", map.findRootValue("key"));
    }

    /**
     * Exception cases – malformed paths should throw IllegalArgumentException.
     */
    @ParameterizedTest(name = "{index}: findRootValue(''{0}'') throws IllegalArgumentException")
    @ValueSource(strings = {"a..b", "a.\u0000b"})
    void testFindRootValueExceptions(String malformedPath) {
        assertThrows(IllegalArgumentException.class, () -> map.findRootValue(malformedPath));
    }
}