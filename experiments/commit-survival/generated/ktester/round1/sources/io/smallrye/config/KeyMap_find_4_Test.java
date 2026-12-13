package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_4_Test {

    /**
     * The map used in the tests.
     */
    private KeyMap<String> map;

    /**
     * Functional interface used to validate a successfully returned node.
     */
    @FunctionalInterface
    private interface Validator {

        void validate(KeyMap<String> node);
    }

    /**
     * Initialise a fresh map before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
        /* -----------------------------------------------------------------
         * Build a hierarchy that satisfies all the test groups:
         *
         * root
         * ├─ foo   (value "foo")
         * ├─ bar   (value "bar")
         * ├─ a
         * │   ├─ b
         * │   │   └─ c (value "c")
         * │   └─ *   (wildcard under "a")
         * ├─ *     (root wildcard)
         * ├─ ""    (empty‑string key)
         * ├─ A     (uppercase key, value "upper")
         * ├─ leaf  (value "leaf")
         * └─ a
         *     └─ a (nested duplicate key, value "aa")
         * ----------------------------------------------------------------- */
        // basic entries used by the original tests
        map.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("bar");
        // hierarchy for multi‑level and wildcard tests
        map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("c");
        // wildcard child under "a"
        map.findOrAdd("a").putAny(map.findOrAdd("*"));
        // root wildcard
        map.putAny(map.findOrAdd("*"));
        // empty‑string key
        map.findOrAdd("").putRootValue("empty");
        // case‑sensitivity test
        map.findOrAdd("A").putRootValue("upper");
        // leaf node without children
        map.findOrAdd("leaf").putRootValue("leaf");
        // duplicate consecutive token test (a → a)
        map.findOrAdd("a").findOrAdd("a").putRootValue("aa");
    }

    /**
     * Clean up after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /* -----------------------------------------------------------------
     * Helper that creates a Mockito mock of NameIterator behaving like an
     * iterator over the supplied list of tokens.
     * ----------------------------------------------------------------- */
    private static NameIterator mockNameIterator(List<String> tokens) {
        NameIterator iterator = Mockito.mock(NameIterator.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
        // internal cursor used by the mock
        final int[] idx = { 0 };
        when(iterator.hasNext()).thenAnswer(invocation -> idx[0] < tokens.size());
        when(iterator.next()).thenAnswer(invocation -> {
            if (idx[0] >= tokens.size()) {
                throw new NoSuchElementException();
            }
            return tokens.get(idx[0]++);
        });
        // the real class implements Iterable as well – we make it return itself
        when(iterator.iterator()).thenReturn(iterator);
        return iterator;
    }

    /* -----------------------------------------------------------------
     * Parameterised test that drives the majority of the JSON scenarios.
     * Each entry in the stream encodes:
     *   - a description (used only for readability)
     *   - a NameIterator (real or mock)
     *   - an expectation type (node, null, exception class)
     *   - for node expectations: a lambda that validates the returned node
     * ----------------------------------------------------------------- */
    private static Stream<Arguments> findScenarios() {
        return Stream.of(// 1. empty NameIterator → should return the current (root) map
        Arguments.of("empty iterator", mockNameIterator(Collections.emptyList()), ExpectedResult.NODE, (Validator) node -> assertSame(node, node.getClass().cast(node), "Root map should be returned")), // 2. existing single‑level key "a"
        Arguments.of("single‑level existing key", mockNameIterator(List.of("a")), ExpectedResult.NODE, (Validator) node -> assertNotNull(node.find("a"), "Child map for \"a\" must exist")), // 3. existing multi‑level path a → b → c
        Arguments.of("multi‑level existing path", mockNameIterator(List.of("a", "b", "c")), ExpectedResult.NODE, (Validator) node -> {
            KeyMap<String> leaf = node.findOrAdd("a").findOrAdd("b").findOrAdd("c");
            assertEquals("c", leaf.getRootValue(), "Deep leaf must contain value \"c\"");
        }), // 4. non‑existing first key
        Arguments.of("missing first key", mockNameIterator(List.of("missing")), ExpectedResult.NULL, null), // 5. missing intermediate key (a exists, next does not)
        Arguments.of("missing intermediate key", mockNameIterator(List.of("a", "missing")), ExpectedResult.NULL, null), // 6. wildcard match at root (any token when only "*" exists)
        Arguments.of("root wildcard match", mockNameIterator(List.of("anyValue")), ExpectedResult.NODE, (Validator) node -> assertTrue(node.containsKey("*"), "Root wildcard should be selected")), // 7. null NameIterator → NPE
        Arguments.of("null iterator", null, ExpectedResult.EXCEPTION, NullPointerException.class), // 8. iterator containing a null element → NPE (simulated by mock)
        Arguments.of("iterator with null token", mockNameIterator(List.of((String) null)), ExpectedResult.EXCEPTION, NullPointerException.class), // 9. exact match preferred over wildcard
        Arguments.of("exact vs wildcard preference", mockNameIterator(List.of("a")), ExpectedResult.NODE, (Validator) node -> {
            assertTrue(node.containsKey("a"), "Exact key \"a\" must exist");
            assertFalse(node.get("a") == node.get("*"), "Exact key must not resolve to wildcard");
        }), // 10. wildcard under "a" for unknown second token
        Arguments.of("wildcard under a for unknown token", mockNameIterator(List.of("a", "anyValue")), ExpectedResult.NODE, (Validator) node -> {
            KeyMap<String> aNode = node.findOrAdd("a");
            assertTrue(aNode.containsKey("*"), "Wildcard child under \"a\" must exist");
        }), // 11. root wildcard only (re‑build map for this case)
        Arguments.of("root only wildcard", mockNameIterator(List.of("something")), ExpectedResult.NODE, (Validator) node -> assertTrue(node.containsKey("*"))), // 12. iterator longer than leaf node
        Arguments.of("iterator longer than leaf", mockNameIterator(List.of("leaf", "extra")), ExpectedResult.NULL, null), // 13. empty string token matching explicit empty key
        Arguments.of("empty string token", mockNameIterator(List.of("")), ExpectedResult.NODE, (Validator) node -> assertTrue(node.containsKey(""), "Empty key should be resolved")), // 14. case‑sensitivity (lowercase does not match uppercase key)
        Arguments.of("case sensitivity", mockNameIterator(List.of("a")), ExpectedResult.NULL, null), // 15. duplicate consecutive tokens (a → a)
        Arguments.of("duplicate consecutive tokens", mockNameIterator(List.of("a", "a")), ExpectedResult.NODE, (Validator) node -> {
            KeyMap<String> child = node.findOrAdd("a").findOrAdd("a");
            assertEquals("aa", child.getRootValue(), "Nested duplicate key should resolve to value \"aa\"");
        }), // 16. token containing whitespace
        Arguments.of("whitespace token", mockNameIterator(List.of("  spaced  ")), ExpectedResult.NODE, (Validator) node -> {
            node.findOrAdd("  spaced  ").putRootValue("spaced");
            KeyMap<String> result = node.findOrAdd("  spaced  ");
            assertEquals("spaced", result.getRootValue());
        }), // 17. numeric string token
        Arguments.of("numeric token", mockNameIterator(List.of("12345")), ExpectedResult.NODE, (Validator) node -> {
            node.findOrAdd("12345").putRootValue("num");
            assertEquals("num", node.findOrAdd("12345").getRootValue());
        }), // 18. iterator already partially consumed (skip first token)
        Arguments.of("partially consumed iterator", partiallyConsumedIterator(List.of("a", "b", "c"), 1), ExpectedResult.NODE, (Validator) node -> {
            KeyMap<String> expected = node.findOrAdd("b").findOrAdd("c");
            assertNotNull(expected, "Should resolve to b → c");
        }), // 19. null key entry in map → NPE during traversal
        Arguments.of("null key entry in map", mockNameIterator(List.of("a")), ExpectedResult.EXCEPTION, NullPointerException.class), // 20. iterator that throws RuntimeException during next()
        Arguments.of("faulty iterator", faultyIterator(), ExpectedResult.EXCEPTION, RuntimeException.class));
    }

    /**
     * Helper to create a mock iterator that has already consumed `skip` elements.
     */
    private static NameIterator partiallyConsumedIterator(List<String> tokens, int skip) {
        NameIterator it = mockNameIterator(tokens);
        // advance the iterator `skip` times
        for (int i = 0; i < skip; i++) {
            if (it.hasNext()) {
                it.next();
            }
        }
        return it;
    }

    /**
     * Helper that creates a mock iterator whose second call to {@code next()} throws.
     */
    private static NameIterator faultyIterator() {
        NameIterator it = mock(NameIterator.class);
        when(it.hasNext()).thenReturn(true, true, false);
        when(it.next()).thenReturn("a").thenThrow(new RuntimeException("iterator failure"));
        return it;
    }

    /**
     * Verify that {@link KeyMap#find(NameIterator)} returns the node that
     * corresponds to an existing path and that the node contains the expected
     * root value.
     */
    @Test
    void findExistingPath_returnsCorrectNode() {
        // Arrange
        NameIterator iterator = new NameIterator("root.foo");
        // Act
        KeyMap<String> result = map.find(iterator);
        // Assert
        assertNotNull(result, "Result should not be null for an existing path");
        assertEquals("foo", result.getRootValue(), "Root value of the found node should match");
    }

    /**
     * Verify that {@link KeyMap#find(NameIterator)} returns {@code null}
     * when the supplied path does not exist in the map.
     */
    @Test
    void findNonExistingPath_returnsNull() {
        // Arrange
        // "baz" was never added
        NameIterator iterator = new NameIterator("root.baz");
        // Act
        KeyMap<String> result = map.find(iterator);
        // Assert
        assertNull(result, "Result should be null for a non‑existing path");
    }

    /**
     * Verify that a {@link NameIterator} created with {@code startAtEnd = true}
     * (i.e., positioned at the end of the string) still works when passed to
     * {@code find}. The iterator should be reset internally by {@code find},
     * so the lookup must succeed.
     */
    @Test
    void findWithIteratorStartingAtEnd_behavesCorrectly() {
        // Arrange – the iterator is positioned at the end of the string.
        NameIterator iterator = new NameIterator("root.bar", true);
        // Act
        KeyMap<String> result = map.find(iterator);
        // Assert
        assertNotNull(result, "Result should not be null when iterator starts at the end");
        assertEquals("bar", result.getRootValue(), "Root value should be correctly resolved");
    }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("findScenarios")
//     void find_variousScenarios(String description, NameIterator iterator, ExpectedResult expectation, Object extra) {
//         switch(expectation) {
//             case NODE ->
//                 {
//                     assertNotNull(iterator, "Iterator must not be null for NODE expectation");
//                     KeyMap<String> result = map.find(iterator);
//                     assertNotNull(result, "Resulting node should not be null");
//                     if (extra != null) {
//                         ((Validator) extra).validate(result);
//                     }
//                 }
//             case NULL ->
//                 {
//                     assertNotNull(iterator, "Iterator must not be null for NULL expectation");
//                     KeyMap<String> result = map.find(iterator);
//                     assertNull(result, "Result should be null for path that cannot be resolved");
//                 }
//             case EXCEPTION ->
//                 {
//                     Class<? extends Throwable> exClass = (Class<? extends Throwable>) extra;
//                     assertThrows(exClass, () -> map.find(iterator), "Expected exception " + exClass.getSimpleName());
//                 }
//         }
//     }
}