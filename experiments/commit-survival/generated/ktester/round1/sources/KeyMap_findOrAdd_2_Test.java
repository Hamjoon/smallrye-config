package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_2_Test {

    private KeyMap<String> map;

    /**
     * Iterable whose iterator throws a RuntimeException after two elements.
     */
    private static class ThrowAfterTwoIterable implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                int count = 0;

                @Override
                public boolean hasNext() {
                    return count < 3;
                }

                @Override
                public String next() {
                    count++;
                    if (count == 3) {
                        throw new RuntimeException("forced after two elements");
                    }
                    return "v" + count;
                }
            };
        }
    }

    /**
     * Iterable whose iterator() method returns null.
     */
    private static class NullIteratorIterable implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            return null;
        }
    }

    /**
     * Iterable whose iterator's hasNext() throws on the second call.
     */
    private static class HasNextThrowsIterable implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                boolean first = true;

                @Override
                public boolean hasNext() {
                    if (first) {
                        first = false;
                        return true;
                    }
                    throw new RuntimeException("hasNext failure");
                }

                @Override
                public String next() {
                    return "x";
                }
            };
        }
    }

    /**
     * Iterable whose iterator's next() throws on the first element.
     */
    private static class NextThrowsIterable implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public String next() {
                    if (first) {
                        first = false;
                        throw new RuntimeException("next failure");
                    }
                    return "y";
                }
            };
        }
    }

    /**
     * Iterable that returns a pre‑created iterator; the underlying list is
     * mutated after iterator creation to provoke ConcurrentModificationException.
     */
    private static class PreCreatedIteratorIterable implements Iterable<String> {

        private final Iterator<String> iterator;

        PreCreatedIteratorIterable(Iterator<String> iterator) {
            this.iterator = iterator;
        }

        @Override
        public Iterator<String> iterator() {
            return iterator;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the map (not strictly necessary but keeps the intent clear)
        map.clear();
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// empty iterable -> returns same map
        Arguments.of(Collections.emptyList(), (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> result = m.findOrAdd(Collections.emptyList());
            assertSame(m, result, "Empty iterable should return the original map");
        }), // single key
        Arguments.of(List.of("alpha"), (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> leaf = m.findOrAdd(List.of("alpha"));
            assertNotNull(leaf, "Leaf should not be null");
            assertSame(leaf, m.get("alpha"), "Returned leaf should be stored under key \"alpha\"");
        }), // multiple keys
        Arguments.of(List.of("level1", "level2", "level3"), (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> leaf = m.findOrAdd(List.of("level1", "level2", "level3"));
            assertNotNull(leaf, "Leaf should not be null");
            assertNotNull(m.get("level1"));
            assertNotNull(m.get("level1").get("level2"));
            assertSame(leaf, m.get("level1").get("level2").get("level3"));
        }), // existing path reuse
        Arguments.of(List.of("root", "branch"), (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> first = m.findOrAdd(List.of("root", "branch"));
            KeyMap<String> second = m.findOrAdd(List.of("root", "branch"));
            assertSame(first, second, "Existing path should reuse the same leaf node");
        }));
    }

    @Test
    void findOrAddIterableSimplePath() {
        // GIVEN
        List<String> path = List.of("root", "foo", "bar");
        // WHEN
        map.findOrAdd(path).putRootValue("baz");
        // THEN
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        // also verify that a sub‑path without the final segment does not have a root value
        assertNull(map.findRootValue("root.foo"));
    }

    @Test
    void findOrAddIterableWithWildcard() {
        // GIVEN
        List<String> wildcardPath = List.of("root", "foo", "*");
        // WHEN
        map.findOrAdd(wildcardPath).putRootValue("wild");
        // THEN
        assertEquals("wild", map.findRootValue("root.foo.any"));
        assertEquals("wild", map.findRootValue("root.foo.another"));
        // The exact wildcard node itself should also resolve
        assertEquals("wild", map.findRootValue("root.foo.*"));
        // A non‑matching path must remain null
        assertNull(map.findRootValue("root.bar"));
    }

    @Test
    void findOrAddIterableMixedWithStarAndExtraSegment() {
        // GIVEN
        List<String> base = List.of("root", "foo", "*", "baz");
        // WHEN
        map.findOrAdd(base).putRootValue("final");
        // THEN
        assertEquals("final", map.findRootValue("root.foo.any.baz"));
        assertEquals("final", map.findRootValue("root.foo.something.baz"));
        // Paths that miss the trailing segment should be null
        assertNull(map.findRootValue("root.foo.any"));
    }

    @Test
    void findOrAddEmptyIterableReturnsRoot() {
        // GIVEN
        List<String> empty = Collections.emptyList();
        // WHEN
        KeyMap<String> result = map.findOrAdd(empty);
        // THEN
        // An empty iterable should return the map itself (the root node)
        assertSame(map, result);
        // Adding a root value via the returned node should be retrievable directly
        result.putRootValue("rootValue");
        assertEquals("rootValue", map.findRootValue(""));
    }

    @Test
    void findOrAddIterableFromStream() {
        // GIVEN
        List<String> path = Stream.of("a", "b", "c").toList();
        // WHEN
        map.findOrAdd(path).putRootValue("value");
        // THEN
        assertEquals("value", map.findRootValue("a.b.c"));
        // Verify that intermediate nodes have no root value
        assertNull(map.findRootValue("a"));
        assertNull(map.findRootValue("a.b"));
    }

    @ParameterizedTest(name = "[{index}] basic behavior with iterable {0}")
    @MethodSource("basicBehaviorProvider")
    void findOrAddBasicBehavior(Object ignored, Consumer<KeyMap<String>> assertion) {
        // The first argument is only used for display; the actual work is in the consumer.
        assertion.accept(map);
    }

    @Test
    void findOrAddNullIterableThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.findOrAdd((Iterable<String>) null));
    }

    @Test
    void findOrAddIterableContainingNullElementThrowsNPE() {
        List<String> withNull = Arrays.asList("valid", null, "another");
        assertThrows(NullPointerException.class, () -> map.findOrAdd(withNull));
    }

    @Test
    void findOrAddDuplicateConsecutiveKeysCreatesNestedNodes() {
        List<String> dup = List.of("dup", "dup");
        KeyMap<String> leaf = map.findOrAdd(dup);
        assertNotNull(leaf, "Leaf for second \"dup\" must exist");
        KeyMap<String> first = map.get("dup");
        assertNotNull(first, "First level \"dup\" must exist");
        assertSame(leaf, first.get("dup"), "Second level should be child of first level");
    }

    @Test
    void findOrAddEmptyStringKeyIsAccepted() {
        List<String> emptyKey = List.of("");
        KeyMap<String> leaf = map.findOrAdd(emptyKey);
        assertNotNull(leaf, "Leaf for empty string key must exist");
        assertSame(leaf, map.get(""), "Empty string key should map to the leaf");
    }

    @Test
    void findOrAddSpecialCharacterKeysAreHandled() {
        List<String> specials = List.of("key with spaces", "key/with/slash", "key\\with\\backslashes", "key\u0000null");
        KeyMap<String> leaf = map.findOrAdd(specials);
        assertNotNull(leaf, "Leaf for special character keys must exist");
        // walk the chain to ensure each key created a node
        KeyMap<String> cur = map;
        for (String k : specials) {
            cur = cur.get(k);
            assertNotNull(cur, "Node for key \"" + k + "\" should exist");
        }
        assertSame(leaf, cur, "Final leaf should be the one returned by findOrAdd");
    }

    @Test
    void findOrAddLongChainCreatesDeepNesting() {
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            many.add("k" + i);
        }
        KeyMap<String> leaf = map.findOrAdd(many);
        assertNotNull(leaf, "Leaf for long chain must exist");
        // Verify depth by walking down the map
        KeyMap<String> cur = map;
        for (int i = 0; i < 100; i++) {
            cur = cur.get("k" + i);
            assertNotNull(cur, "Node k" + i + " should exist");
        }
        assertSame(leaf, cur, "The deepest node should be the leaf returned");
    }

    @Test
    void findOrAddLinkedHashSetPreservesInsertionOrder() {
        LinkedHashSet<String> set = new LinkedHashSet<>(Arrays.asList("first", "second", "third"));
        KeyMap<String> leaf = map.findOrAdd(set);
        assertNotNull(leaf, "Leaf for LinkedHashSet should exist");
        // Verify chain order
        KeyMap<String> cur = map;
        for (String key : set) {
            cur = cur.get(key);
            assertNotNull(cur, "Node for \"" + key + "\" should exist");
        }
        assertSame(leaf, cur, "Returned leaf should be the deepest node");
    }

    @Test
    void findOrAddIteratorThrowsRuntimeExceptionDuringIteration() {
        Iterable<String> iterable = new ThrowAfterTwoIterable();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.findOrAdd(iterable));
        assertEquals("forced after two elements", ex.getMessage());
    }

    @Test
    void findOrAddIterableWithNullIteratorThrowsNPE() {
        Iterable<String> iterable = new NullIteratorIterable();
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iterable));
    }

    @Test
    void findOrAddIterableIteratorHasNextThrowsRuntimeException() {
        Iterable<String> iterable = new HasNextThrowsIterable();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.findOrAdd(iterable));
        assertEquals("hasNext failure", ex.getMessage());
    }

    @Test
    void findOrAddIterableIteratorNextThrowsRuntimeException() {
        Iterable<String> iterable = new NextThrowsIterable();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.findOrAdd(iterable));
        assertEquals("next failure", ex.getMessage());
    }

    @Test
    void findOrAddIterableConcurrentModificationException() {
        List<String> backing = new ArrayList<>(Arrays.asList("first", "second", "third"));
        // iterator captured now
        Iterator<String> it = backing.iterator();
        // modify after iterator creation
        backing.add("fourth");
        Iterable<String> iterable = new PreCreatedIteratorIterable(it);
        assertThrows(ConcurrentModificationException.class, () -> map.findOrAdd(iterable));
    }
}