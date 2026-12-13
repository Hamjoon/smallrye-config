package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_2_Test {

    private KeyMap<String> map;

    /**
     * Helper holder for a single test case.
     */
    private static final class TestCase {

        final Iterable<String> iterable;

        // Boolean or Class<? extends Throwable>
        final Object expected;

        final String description;

        // may be null
        final Consumer<KeyMap<String>> mapSetup;

        TestCase(Iterable<String> iterable, Object expected, String description, Consumer<KeyMap<String>> mapSetup) {
            this.iterable = iterable;
            this.expected = expected;
            this.description = description;
            this.mapSetup = mapSetup;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh map for each test
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        map = null;
    }

    /* ------------------- Group: Result is null (path not present) ------------------- */
    static Stream<TestCase> nullPathProvider() {
        return Stream.of(new TestCase(List.of("missing"), false, "The iterable contains a key that does not exist in the map, so find(i.iterator()) returns null.", null));
    }

    /* ------------------- Group: Empty iterable with root value ------------------- */
    static Stream<TestCase> emptyIterableWithRootProvider() {
        return Stream.of(new TestCase(Collections.emptyList(), true, "Empty iterable, root has a value, should return true.", m -> m.putRootValue("rootValue")));
    }

    /* ------------------- Group: Empty iterable without root value ------------------- */
    static Stream<TestCase> emptyIterableWithoutRootProvider() {
        return Stream.of(new TestCase(Collections.emptyList(), false, "Empty iterable, root has no value, should return false.", null));
    }

    /* ------------------- Group: Existing path with root value ------------------- */
    static Stream<TestCase> existingPathWithRootProvider() {
        return Stream.of(new TestCase(List.of("a", "b"), true, "Path a→b exists and leaf node has a root value.", m -> m.findOrAdd("a", "b").putRootValue("leaf")));
    }

    /* ------------------- Group: Existing path without root value ------------------- */
    static Stream<TestCase> existingPathWithoutRootProvider() {
        return Stream.of(new TestCase(List.of("a", "c"), false, "Path a→c exists but leaf node has no root value.", // no putRootValue
        m -> m.findOrAdd("a", "c")));
    }

    /* ------------------- Group: Null iterable throws NullPointerException ------------------- */
    static Stream<TestCase> nullIterableProvider() {
        return Stream.of(new TestCase(null, NullPointerException.class, "Passing a null reference for the iterable should cause NPE.", null));
    }

    /* ------------------- Group: Iterable containing null element throws NPE ------------------- */
    static Stream<TestCase> iterableWithNullElementProvider() {
        return Stream.of(new TestCase(List.of("a", null, "b"), NullPointerException.class, "Iterable contains a null element; find should encounter NPE.", null));
    }

    /* ------------------- Group: Partial missing intermediate key returns false ------------------- */
    static Stream<TestCase> partialMissingIntermediateProvider() {
        return Stream.of(new TestCase(List.of("a", "missing", "b"), false, "First segment exists, second does not; should return false.", // only 'a' exists
        m -> m.findOrAdd("a")));
    }

    /* ------------------- Group: Iterable with null iterator throws NPE ------------------- */
    static Stream<TestCase> iterableWithNullIteratorProvider() {
        Iterable<String> iterable = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                // deliberately broken
                return null;
            }
        };
        return Stream.of(new TestCase(iterable, NullPointerException.class, "Iterable's iterator() returns null; should cause NPE.", null));
    }

    /* ------------------- Group: Iterator throws IllegalStateException ------------------- */
    static Stream<TestCase> iteratorThrowsIllegalStateProvider() {
        Iterable<String> iterable = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    private boolean first = true;

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        if (first) {
                            first = false;
                            throw new IllegalStateException("iterator failure");
                        }
                        return null;
                    }
                };
            }
        };
        return Stream.of(new TestCase(iterable, IllegalStateException.class, "Iterator throws IllegalStateException during next(); should propagate.", null));
    }

    /* ------------------- Group: Iterator throws ConcurrentModificationException ------------------- */
    static Stream<TestCase> iteratorThrowsConcurrentModificationProvider() {
        Iterable<String> iterable = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    private boolean first = true;

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public String next() {
                        if (first) {
                            first = false;
                            throw new ConcurrentModificationException("modification detected");
                        }
                        return null;
                    }
                };
            }
        };
        return Stream.of(new TestCase(iterable, ConcurrentModificationException.class, "Iterator throws ConcurrentModificationException; should bubble up.", null));
    }

    @Test
    void hasRootValue_whenExactPathExists_returnsTrue() {
        // given
        map.findOrAdd("root").findOrAdd("foo").putRootValue("value");
        // when
        boolean result = map.hasRootValue(List.of("root", "foo"));
        // then
        assertTrue(result, "hasRootValue should be true for an existing exact path");
    }

    @Test
    void hasRootValue_whenPathDoesNotExist_returnsFalse() {
        // given – map is empty
        // when
        boolean result = map.hasRootValue(List.of("missing", "path"));
        // then
        assertFalse(result, "hasRootValue should be false when the path cannot be resolved");
    }

    @Test
    void hasRootValue_whenWildcardMatches_returnsTrue() {
        // given
        map.findOrAdd("root", "foo", "*").putRootValue("wildcardValue");
        // when – any concrete segment after the wildcard should resolve to the same node
        boolean resultBar = map.hasRootValue(List.of("root", "foo", "bar"));
        boolean resultBaz = map.hasRootValue(List.of("root", "foo", "baz"));
        // then
        assertTrue(resultBar, "Wildcard should match 'bar' segment");
        assertTrue(resultBaz, "Wildcard should match 'baz' segment");
    }

    @Test
    void hasRootValue_whenWildcardNodeHasNoRootValue_returnsFalse() {
        // given – only the parent node has a root value, the wildcard node does not
        map.findOrAdd("root", "foo").putRootValue("parentValue");
        // no root value set on the wildcard node
        map.findOrAdd("root", "foo", "*");
        // when
        boolean result = map.hasRootValue(List.of("root", "foo", "anything"));
        // then
        assertFalse(result, "Wildcard node without a root value should yield false");
    }

    @Test
    void hasRootValue_withEmptySegment_returnsFalse() {
        // given
        map.findOrAdd("root", "foo", "*").putRootValue("value");
        // when – an empty segment is part of the iterable
        boolean result = map.hasRootValue(List.of("root", "foo", ""));
        // then
        assertFalse(result, "Empty segment should not be considered a valid path");
    }

    @Test
    void hasRootValue_onRootWhenRootHasValue_returnsTrue() {
        // given
        map.putRootValue("rootValue");
        // when – empty iterable means “stay on the current node”
        boolean result = map.hasRootValue(Collections.emptyList());
        // then
        assertTrue(result, "hasRootValue should be true when the root itself holds a value");
    }

    @Test
    void hasRootValue_onRootWhenRootHasNoValue_returnsFalse() {
        // given – map is freshly created with no root value
        // when
        boolean result = map.hasRootValue(Collections.emptyList());
        // then
        assertFalse(result, "hasRootValue should be false when the root has no value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullPathProvider")
    void hasRootValue_resultIsNull_pathNotPresent(TestCase tc) {
        if (tc.mapSetup != null)
            tc.mapSetup.accept(map);
        boolean result = map.hasRootValue(tc.iterable);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyIterableWithRootProvider")
    void hasRootValue_emptyIterable_withRootValue(TestCase tc) {
        if (tc.mapSetup != null)
            tc.mapSetup.accept(map);
        boolean result = map.hasRootValue(tc.iterable);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyIterableWithoutRootProvider")
    void hasRootValue_emptyIterable_withoutRootValue(TestCase tc) {
        if (tc.mapSetup != null)
            tc.mapSetup.accept(map);
        boolean result = map.hasRootValue(tc.iterable);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("existingPathWithRootProvider")
    void hasRootValue_existingPath_withRootValue(TestCase tc) {
        if (tc.mapSetup != null)
            tc.mapSetup.accept(map);
        boolean result = map.hasRootValue(tc.iterable);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("existingPathWithoutRootProvider")
    void hasRootValue_existingPath_withoutRootValue(TestCase tc) {
        if (tc.mapSetup != null)
            tc.mapSetup.accept(map);
        boolean result = map.hasRootValue(tc.iterable);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullIterableProvider")
    void hasRootValue_nullIterable_throwsNPE(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> map.hasRootValue(tc.iterable), tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("iterableWithNullElementProvider")
    void hasRootValue_iterableWithNullElement_throwsNPE(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> map.hasRootValue(tc.iterable), tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("partialMissingIntermediateProvider")
    void hasRootValue_partialMissingIntermediate_returnsFalse(TestCase tc) {
        if (tc.mapSetup != null)
            tc.mapSetup.accept(map);
        boolean result = map.hasRootValue(tc.iterable);
        assertEquals(tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("iterableWithNullIteratorProvider")
    void hasRootValue_iterableWithNullIterator_throwsNPE(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> map.hasRootValue(tc.iterable), tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("iteratorThrowsIllegalStateProvider")
    void hasRootValue_iteratorThrowsIllegalStateException(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> map.hasRootValue(tc.iterable), tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("iteratorThrowsConcurrentModificationProvider")
    void hasRootValue_iteratorThrowsConcurrentModificationException(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> map.hasRootValue(tc.iterable), tc.description);
    }
}
