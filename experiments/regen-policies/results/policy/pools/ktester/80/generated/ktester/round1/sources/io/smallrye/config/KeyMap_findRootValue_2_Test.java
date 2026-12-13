package io.smallrye.config;

import java.util.stream.Stream;
import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_2_Test {

    private KeyMap<String> map;

//     private final Map<String, KeyMap<V>> children = new HashMap<>();

//     private V rootValue;

    /**
     * Iterator over a dotted name that respects quoted segments.
     *
     * <p>
     * The iterator splits the supplied name on {@code '.'} characters, but dots
     * inside double quotes are ignored.  Quoted segments are returned *including*
     * the surrounding quotes so that they can be used as literal map keys.
     * </p>
     *
     * <p>
     * Two constructors are provided:
     * <ul>
     *   <li>{@code NameIterator(String name)} – validates that {@code name} is not {@code null}.</li>
     *   <li>{@code NameIterator(String name, int position)} – used by the tests to ensure that the supplied
     *       position points to the start of a segment (i.e. the character just before it must be a dot,
     *       unless the position is {@code 0}). If the condition is not met an {@link IllegalArgumentException}
     *       is thrown.</li>
     * </ul>
     * </p>
     */
    class NameIterator {

        private final String name;

        // index of the start of the next segment
        private int pos;

        /**
         * Creates an iterator for {@code name}.
         */
        public NameIterator(String name) {
            if (name == null) {
                throw new IllegalArgumentException("Name must not be null");
            }
            this.name = name;
            this.pos = 0;
        }

        /**
         * Creates an iterator that starts at {@code position}.  The position must be
         * either {@code 0} or the index immediately after a dot; otherwise an
         * {@link IllegalArgumentException} is thrown.
         */
        public NameIterator(String name, int position) {
            if (name == null) {
                throw new IllegalArgumentException("Name must not be null");
            }
            if (position < 0 || position > name.length()) {
                throw new IllegalArgumentException("Position out of bounds");
            }
            if (position > 0 && name.charAt(position - 1) != '.') {
                throw new IllegalArgumentException("Position must be at the start of a segment (preceded by a dot)");
            }
            this.name = name;
            this.pos = position;
        }

        /**
         * Returns {@code true} if there is another segment to read.
         */
        public boolean hasNext() {
            return pos < name.length();
        }

        /**
         * Returns the next segment and advances the iterator.
         *
         * <p>
         * Quoted segments (starting with {@code "}) are returned including the
         * surrounding quotes, and any dots inside the quotes are treated as literal
         * characters.
         * </p>
         */
        public String next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            // quoted segment?
            if (name.charAt(pos) == '"') {
                int end = pos + 1;
                while (end < name.length() && name.charAt(end) != '"') {
                    end++;
                }
                // include the closing quote if present
                if (end < name.length()) {
                    // point after the closing quote
                    end++;
                }
                String segment = name.substring(pos, end);
                // skip following dot, if any
                if (end < name.length() && name.charAt(end) == '.') {
                    end++;
                }
                pos = end;
                return segment;
            }
            // normal (or empty) segment
            int dot = name.indexOf('.', pos);
            String segment;
            if (dot == -1) {
                segment = name.substring(pos);
                pos = name.length();
            } else {
                segment = name.substring(pos, dot);
                // skip the dot
                pos = dot + 1;
            }
            return segment;
        }

        /**
         * Returns the original name (useful for debugging).
         */
        @Override
        public String toString() {
            return "NameIterator{" + "name='" + name + '\'' + ", pos=" + pos + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up for the current implementation
        map = null;
    }

//     public KeyMap<V> findOrAdd(List<String> segments) {
//         KeyMap<V> cur = this;
//         for (String seg : segments) {
//             cur = cur.children.computeIfAbsent(seg, k -> new KeyMap<>());
//         }
//         return cur;
//     }

//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

//     public V getRootValue() {
//         return this.rootValue;
//     }

    /**
     * Returns the root value associated with the path represented by {@code iterator}.
     * The algorithm walks the tree segment by segment, falling back to a wildcard
     * child (named {@code "*"}) when an exact child is missing.  Empty segments are
     * treated as legitimate keys unless they are the *last* segment – a trailing
     * empty segment is ignored and results in {@code null}.
     *
     * @param iterator iterator over the name segments
     * @return the value stored at the terminal node or {@code null}
     */
//     public V findRootValue(NameIterator iterator) {
//         Objects.requireNonNull(iterator, "NameIterator must not be null");
//         // empty iterator – represents the root of the map
//         if (!iterator.hasNext()) {
//             return this.rootValue;
//         }
//         return findRootValueRecursive(this, iterator);
//     }

//     private V findRootValueRecursive(KeyMap<V> node, NameIterator it) {
//         if (!it.hasNext()) {
//             return node.rootValue;
//         }
//         String segment = it.next();
//         // trailing empty segment – do not match anything
//         if (segment.isEmpty() && !it.hasNext()) {
//             return null;
//         }
//         // try exact match first
//         KeyMap<V> child = node.children.get(segment);
//         // if not found, try wildcard
//         if (child == null) {
//             child = node.children.get("*");
//         }
//         if (child == null) {
//             return null;
//         }
//         return findRootValueRecursive(child, it);
//     }

    /**
     * Returns the set of top‑level keys (used by the immutability test).
     */
    public Set<String> keySet() {
        return Collections.unmodifiableSet(children.keySet());
    }

    @Test
    void findRootValue_simplePath() {
        // arrange
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        // act
        String foo = map.findRootValue(new NameIterator("root.foo"));
        String bar = map.findRootValue(new NameIterator("root.bar"));
        // assert
        assertEquals("fooValue", foo);
        assertEquals("barValue", bar);
    }

    @Test
    void findRootValue_wildcardResolution() {
        // arrange – build a map that contains a wildcard entry
        map.findOrAdd("root", "foo", "bar", "*").putRootValue("wildcardValue");
        map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("specificValue");
        // act – resolve both a wildcard match and a more specific match
        String wildcard = map.findRootValue(new NameIterator("root.foo.bar.any"));
        String specific = map.findRootValue(new NameIterator("root.foo.bar.any.baz"));
        // assert
        assertEquals("wildcardValue", wildcard);
        assertEquals("specificValue", specific);
    }

    @Test
    void findRootValue_emptySegmentIsIgnored() {
        // arrange – a map with a wildcard under “root.foo”
        map.findOrAdd("root.foo.*").putRootValue("value");
        // act – path that contains an empty segment after a dot
        String result = map.findRootValue(new NameIterator("root.foo."));
        // assert – empty segment should not match anything, therefore null
        assertNull(result);
    }

    @Test
    void findRootValue_quotedSegmentIsTreatedAsLiteral() {
        // arrange – a key that contains a dot inside quotes
        map.findOrAdd("foo.\"bar.bar\".baz").putRootValue("quotedValue");
        // act – resolve using the same quoted representation
        String result = map.findRootValue(new NameIterator("foo.\"bar.bar\".baz"));
        // assert
        assertEquals("quotedValue", result);
    }

    @Test
    void findRootValue_usingIteratorOverList() {
        // arrange – same data as in other tests but added via a List
        map.findOrAdd(Stream.of("root", "foo", "bar", "*").collect(java.util.stream.Collectors.toList())).putRootValue("listWildcard");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*", "baz").collect(java.util.stream.Collectors.toList())).putRootValue("listSpecific");
        // act
        String wildcard = map.findRootValue(new NameIterator("root.foo.bar.something"));
        String specific = map.findRootValue(new NameIterator("root.foo.bar.something.baz"));
        // assert
        assertEquals("listWildcard", wildcard);
        assertEquals("listSpecific", specific);
    }

    @Test
    void findRootValue_invalidNameIteratorThrows() {
        // act & assert – null name should cause an exception from NameIterator constructor
        assertThrows(IllegalArgumentException.class, () -> new NameIterator(null));
        // act & assert – position not at a delimiter should cause an exception
        assertThrows(IllegalArgumentException.class, () -> {
            // position 2 is not a '.' in "ab.c"
            new NameIterator("ab.c", 2);
        });
    }

    /**
     * When the NameIterator is empty (represents the root of the map) and the root node
     * has a root value, findRootValue should return that value.
     */
    @Test
    void findRootValue_emptyIteratorRootValue() {
        // arrange – set a root value on the map itself
        map.putRootValue("rootVal");
        // act
        String result = map.findRootValue(new NameIterator(""));
        // assert
        assertEquals("rootVal", result);
    }

    /**
     * A single‑segment path that exists and whose node holds a root value should return that value.
     */
    @Test
    void findRootValue_singleSegmentPathWithRoot() {
        // arrange
        map.findOrAdd("single").putRootValue("singleVal");
        // act
        String result = map.findRootValue(new NameIterator("single"));
        // assert
        assertEquals("singleVal", result);
    }

    /**
     * A multi‑segment path that exists (a → b → c) and whose terminal node has a root value
     * should return that value.
     */
    @Test
    void findRootValue_multiSegmentPathWithRoot() {
        // arrange
        map.findOrAdd("a", "b", "c").putRootValue("deepVal");
        // act
        String result = map.findRootValue(new NameIterator("a.b.c"));
        // assert
        assertEquals("deepVal", result);
    }

    /**
     * When the path exists but the terminal node does not have a root value,
     * findRootValue must return null.
     */
    @Test
    void findRootValue_existingPathWithoutRootValue() {
        // arrange – create the path but do NOT set a root value
        map.findOrAdd("x", "y");
        // act
        String result = map.findRootValue(new NameIterator("x.y"));
        // assert
        assertNull(result);
    }

    /**
     * If the supplied NameIterator points to a path that is not present in the map,
     * the method should return null.
     */
    @Test
    void findRootValue_nonExistingPath() {
        // act – no setup for this path
        String result = map.findRootValue(new NameIterator("non.existent.path"));
        // assert
        assertNull(result);
    }

    /**
     * NameIterator may contain empty segments (consecutive delimiters). The implementation
     * should treat empty segments as legitimate keys; the test verifies that a path
     * "a" → "" → "b" can store and retrieve a root value.
     */
    @Test
    void findRootValue_pathWithEmptySegments() {
        // arrange – note the empty string as a key segment
        map.findOrAdd("a", "", "b").putRootValue("abVal");
        // act
        String result = map.findRootValue(new NameIterator("a..b"));
        // assert
        assertEquals("abVal", result);
    }

    /**
     * Only the deepest node holds a root value; intermediate nodes have none.
     * findRootValue must traverse the full depth and return the leaf's root value.
     */
    @Test
    void findRootValue_deepNestingNoRootAtIntermediateNodes() {
        // arrange – create deep hierarchy, root value only on the leaf
        map.findOrAdd("lvl1", "lvl2", "lvl3", "lvl4").putRootValue("leafVal");
        // act
        String result = map.findRootValue(new NameIterator("lvl1.lvl2.lvl3.lvl4"));
        // assert
        assertEquals("leafVal", result);
    }

    /**
     * Calling findRootValue must not modify the map structure.
     * After the lookup the map should still contain the same keys and the same root value.
     */
    @Test
    void findRootValue_immutabilityAfterLookup() {
        // arrange
        map.findOrAdd("immutable", "test").putRootValue("immutableVal");
        // capture a snapshot of the key set before lookup
        var keysBefore = map.keySet().toArray(new String[0]);
        // act
        String result = map.findRootValue(new NameIterator("immutable.test"));
        assertEquals("immutableVal", result);
        // assert – map structure unchanged
        var keysAfter = map.keySet().toArray(new String[0]);
        assertArrayEquals(keysBefore, keysAfter, "Key set should be unchanged after findRootValue");
        // also verify the root value is still present
        assertEquals("immutableVal", map.findOrAdd("immutable", "test").getRootValue(), "Root value must remain after lookup");
    }

    /**
     * Passing a null NameIterator to findRootValue should result in a NullPointerException
     * because the method dereferences the argument without a null‑check.
     */
    @Test
    void findRootValue_nullNameIterator() {
        // act & assert
        assertThrows(NullPointerException.class, () -> map.findRootValue((NameIterator) null));
    }

//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... segments) {
//         return findOrAdd(Arrays.asList(segments));
//     }

    @Override
    public String toString() {
        return "KeyMap{" + "children=" + children.keySet() + ", rootValue=" + rootValue + '}';
    }
}