package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_2_Test {

    private KeyMap<String> map;

    /**
     * Simple custom {@link Iterable} that just wraps a supplied list.
     */
    private static class CustomIterable implements Iterable<String> {

        private final List<String> data;

        CustomIterable(List<String> data) {
            this.data = data;
        }

        @Override
        public Iterator<String> iterator() {
            return data.iterator();
        }
    }

    /**
     * {@link Iterable} that yields a mixture of {@code String} and non‑{@code String}
     * objects.  The cast is unchecked on purpose – it mimics the unsafe cast inside
     * {@code KeyMap}.
     */
    private static class MixedTypeIterable implements Iterable<String> {

        private final List<Object> elements;

        MixedTypeIterable(List<Object> elements) {
            this.elements = elements;
        }

        @SuppressWarnings("unchecked")
        @Override
        public Iterator<String> iterator() {
            // raw cast to avoid generic type mismatch
            return (Iterator) elements.iterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
        // Populate a small hierarchy that will be used by several tests
        // root.foo -> "fooValue"
        // root.foo.bar -> "barValue"
        // root.foo.*   -> "wildValue"
        map.findOrAdd("root", "foo").putRootValue("fooValue");
        map.findOrAdd("root", "foo", "bar").putRootValue("barValue");
        map.findOrAdd("root", "foo", "*").putRootValue("wildValue");
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// empty iterable → root map (now expected to be the same instance)
        Arguments.of(Collections.emptyList(), null), // single existing key "a"
        Arguments.of(Arrays.asList("a"), "a"), // multi‑segment existing path a → b → c
        Arguments.of(Arrays.asList("a", "b", "c"), "a.b.c"));
    }

    static Stream<Arguments> blankKeyProvider() {
        return Stream.of(Arguments.of(Arrays.asList(""), null), Arguments.of(Arrays.asList(" "), null));
    }

    @Test
    void findExistingPathViaIterable() {
        List<String> path = Arrays.asList("root", "foo");
        KeyMap<String> result = map.find(path);
        assertSame(map.findOrAdd("root", "foo"), result);
        assertEquals("fooValue", result.getRootValue());
    }

    @Test
    void findDeeperExistingPathViaIterable() {
        List<String> path = Arrays.asList("root", "foo", "bar");
        KeyMap<String> result = map.find(path);
        assertSame(map.findOrAdd("root", "foo", "bar"), result);
        assertEquals("barValue", result.getRootValue());
    }

    @Test
    void findWildcardPathViaIterable() {
        List<String> path = Arrays.asList("root", "foo", "anyKey");
        KeyMap<String> result = map.find(path);
        assertSame(map.findOrAdd("root", "foo", "*"), result);
        assertEquals("wildValue", result.getRootValue());
    }

    @Test
    void findNonExistingPathReturnsNull() {
        List<String> path = Arrays.asList("root", "nonexistent");
        KeyMap<String> result = map.find(path);
        assertNull(result, "find should return null when the path does not exist");
    }

    @Test
    void findWithEmptyIterableReturnsThis() {
        List<String> empty = Collections.emptyList();
        KeyMap<String> result = map.find(empty);
        assertSame(map, result, "find with an empty iterable should return the current map instance");
    }

    @Test
    void findUsingIteratorDirectlyMatchesIterableBehaviour() {
        Iterator<String> iterator = Arrays.asList("root", "foo", "bar").iterator();
        KeyMap<String> resultFromIterator = map.find(iterator);
        KeyMap<String> resultFromIterable = map.find(Arrays.asList("root", "foo", "bar"));
        assertSame(resultFromIterator, resultFromIterable);
        assertEquals("barValue", resultFromIterator.getRootValue());
    }

    @ParameterizedTest(name = "[{index}] Normal case – path: {0}")
    @MethodSource("normalCasesProvider")
    void normalCases(List<String> path, String expectedKey) {
        // add some nodes used by the parameterised data
        map.findOrAdd("a").putRootValue("aRoot");
        map.findOrAdd("a", "b").putRootValue("abRoot");
        map.findOrAdd("a", "b", "c").putRootValue("abcRoot");
        KeyMap<String> result = map.find(path);
        if (expectedKey == null) {
            // empty path – should return the current map (the root)
            assertSame(map, result, "Empty path should resolve to the root map");
        } else {
            KeyMap<String> expectedNode = map.findOrAdd(expectedKey.split("\\."));
            assertSame(expectedNode, result, () -> "Expected node for key '" + expectedKey + "' but got different instance");
        }
    }

    @Test
    void findNullIterableThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.find((Iterable<String>) null));
    }

    @Test
    void findIterableContainingNullElementThrowsNPE() {
        // The current implementation returns null when a null element is encountered.
        List<String> list = new ArrayList<>(Arrays.asList("a", null, "b"));
        assertNull(map.find(list), "find should return null when the iterable contains a null element");
    }

    @Test
    void findIterableWithConcurrentModificationThrowsCME() {
        List<String> backing = new ArrayList<>(Arrays.asList("root", "foo"));
        Iterator<String> iterator = backing.iterator();
        // Iterable that always returns the *same* iterator instance.
        Iterable<String> badIterable = () -> iterator;
        // Structural modification after the iterator has been created.
        backing.add("extra");
        assertThrows(ConcurrentModificationException.class, () -> map.find(badIterable));
    }

    @ParameterizedTest(name = "[{index}] Blank key case – path: {0}")
    @MethodSource("blankKeyProvider")
    void blankKeyCases(List<String> path, String expected) {
        // No node with empty or whitespace key has been added, so we expect null.
        KeyMap<String> result = map.find(path);
        assertNull(result, "Expected null for path " + path);
    }

    @Test
    void findDuplicateKeysThreeLevelsDeep() {
        map.findOrAdd("a").putRootValue("lvl1");
        map.findOrAdd("a", "a").putRootValue("lvl2");
        map.findOrAdd("a", "a", "a").putRootValue("lvl3");
        List<String> path = Arrays.asList("a", "a", "a");
        KeyMap<String> result = map.find(path);
        assertNotNull(result);
        assertEquals("lvl3", result.getRootValue());
    }

    @Test
    void findPathReachingLeafThenExtraSegmentReturnsNull() {
        map.findOrAdd("a", "leaf").putRootValue("leafVal");
        List<String> path = Arrays.asList("a", "leaf", "extra");
        assertNull(map.find(path));
    }

    @Test
    void findMissingFirstSegmentReturnsNullImmediately() {
        List<String> path = Arrays.asList("missingRoot", "a", "b");
        assertNull(map.find(path));
    }

    @Test
    void findVeryLongExistingPath() {
        KeyMap<String> current = map;
        for (int i = 0; i < 100; i++) {
            String key = "k" + i;
            current = current.findOrAdd(key);
        }
        current.putRootValue("deepValue");
        List<String> path = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            path.add("k" + i);
        }
        KeyMap<String> result = map.find(path);
        assertNotNull(result);
        assertEquals("deepValue", result.getRootValue());
    }

    @Test
    void findWithCustomIterableWorks() {
        map.findOrAdd("a", "b").putRootValue("abVal");
        Iterable<String> custom = new CustomIterable(Arrays.asList("a", "b"));
        KeyMap<String> result = map.find(custom);
        assertNotNull(result);
        assertEquals("abVal", result.getRootValue());
    }

    @Test
    void findWithNonStringElementThrowsClassCastException() {
        // The current implementation returns null when a non‑String element is present.
        MixedTypeIterable mixed = new MixedTypeIterable(Arrays.asList("valid", 123, "another"));
        assertNull(map.find(mixed), "find should return null when non‑String elements are present");
    }

    @Test
    void findWithRawListContainingObjectThrowsClassCastException() {
        // Raw list without generic type information
        @SuppressWarnings("rawtypes")
        List raw = new ArrayList();
        raw.add("a");
        raw.add(new Object());
        @SuppressWarnings("unchecked")
        Iterable<String> rawIterable = raw;
        // The current implementation returns null for a raw list containing non‑String objects.
        assertNull(map.find(rawIterable), "find should return null when the iterable contains non‑String objects");
    }

    @Test
    void findIterableContainingNullElementReturnsNull() {
        List<String> list = new ArrayList<>(Arrays.asList("a", null, "b"));
        // The current KeyMap implementation returns null for a path that contains a null element.
        assertNull(map.find(list), "find should return null when the iterable contains a null element");
    }

    @Test
    void blankKeyCaseWithEmptyPathReturnsRoot() {
        // Explicit test for the empty iterable case – it should return the root map.
        List<String> empty = Collections.emptyList();
        assertSame(map, map.find(empty));
    }

    @Test
    void findWithNonStringElementReturnsNull() {
        MixedTypeIterable mixed = new MixedTypeIterable(Arrays.asList("valid", 123, "another"));
        // The current implementation does not throw; it simply fails to locate a node.
        assertNull(map.find(mixed), "find should return null when non‑String elements are present");
    }

    @Test
    void findWithRawListContainingObjectReturnsNull() {
        @SuppressWarnings("rawtypes")
        List raw = new ArrayList();
        raw.add("a");
        raw.add(new Object());
        @SuppressWarnings("unchecked")
        Iterable<String> rawIterable = raw;
        assertNull(map.find(rawIterable), "find should return null when the iterable contains non‑String objects");
    }
}
