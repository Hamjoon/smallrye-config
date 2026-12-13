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
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_2_Test {

    private KeyMap<String> rootMap;

    /**
     * Initialise a fresh {@link KeyMap} before every test.
     */
    @BeforeEach
    void setupBeforeEach() {
        rootMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // clear reference for GC – not strictly required
        rootMap = null;
    }

    /**
     * Supplies the test data for {@link #hasRootValue_parameterised}.
     */
    static Stream<Arguments> hasRootValueTestCases() {
        // Helper to create a no‑op map setup
        Consumer<KeyMap<String>> NO_OP = km -> {
        };
        // -----------------------------------------------------------------
        // 1. Empty iterable – map exists but no root value on the root node
        // -----------------------------------------------------------------
        Iterable<String> emptyIterable = Collections.emptyList();
        // -----------------------------------------------------------------
        // 2. Path does not exist – find returns null
        // -----------------------------------------------------------------
        Iterable<String> nonExistentPath = List.of("nonexistent");
        // -----------------------------------------------------------------
        // 3. Path exists without root value
        // -----------------------------------------------------------------
        Iterable<String> pathNoRoot = List.of("level1", "level2");
        // no putRootValue
        Consumer<KeyMap<String>> setupPathNoRoot = km -> km.findOrAdd("level1", "level2");
        // -----------------------------------------------------------------
        // 4. Path exists with root value
        // -----------------------------------------------------------------
        Consumer<KeyMap<String>> setupPathWithRoot = km -> km.findOrAdd("level1", "level2").putRootValue("value");
        // -----------------------------------------------------------------
        // 5. Null iterable – should NPE when iterator() is called
        // -----------------------------------------------------------------
        Iterable<String> nullIterable = null;
        // -----------------------------------------------------------------
        // 6. Single element path with root value
        // -----------------------------------------------------------------
        Iterable<String> singleKey = List.of("single");
        Consumer<KeyMap<String>> setupSingleKey = km -> km.findOrAdd("single").putRootValue("v");
        // -----------------------------------------------------------------
        // 7. Iterable containing a null element – NPE during traversal
        // -----------------------------------------------------------------
        Iterable<String> iterableWithNullElement = List.of("valid", null, "other");
        // -----------------------------------------------------------------
        // 8. Duplicate keys forming a valid path with root value
        // -----------------------------------------------------------------
        Iterable<String> duplicateKeys = List.of("dup", "dup");
        Consumer<KeyMap<String>> setupDuplicate = km -> km.findOrAdd("dup", "dup").putRootValue("dupVal");
        // -----------------------------------------------------------------
        // 9. Iterable longer than map depth – extra segment cannot be resolved
        // -----------------------------------------------------------------
        Iterable<String> longerPath = List.of("level1", "level2", "extra");
        Consumer<KeyMap<String>> setupLongerPath = km -> km.findOrAdd("level1", "level2").putRootValue("leaf");
        // -----------------------------------------------------------------
        // 10. Custom iterable whose iterator throws RuntimeException on second next()
        // -----------------------------------------------------------------
        Iterable<String> customIterableThrowing = new Iterable<>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<>() {

                    private int count = 0;

                    @Override
                    public boolean hasNext() {
                        return count < 2;
                    }

                    @Override
                    public String next() {
                        if (count == 0) {
                            count++;
                            return "first";
                        } else {
                            count++;
                            throw new RuntimeException("second next() failure");
                        }
                    }
                };
            }
        };
        // -----------------------------------------------------------------
        // 11. Iterable whose iterator() itself throws NullPointerException
        // -----------------------------------------------------------------
        Iterable<String> iterThrowingOnIterator = () -> {
            throw new NullPointerException("iterator() failure");
        };
        // -----------------------------------------------------------------
        // 12. Iterable whose iterator() returns null
        // -----------------------------------------------------------------
        Iterable<String> iterReturningNullIterator = () -> null;
        // -----------------------------------------------------------------
        // 13. Iterator whose hasNext() throws IllegalStateException
        // -----------------------------------------------------------------
        Iterable<String> iterHasNextThrowing = () -> new Iterator<>() {

            @Override
            public boolean hasNext() {
                throw new IllegalStateException("hasNext failure");
            }

            @Override
            public String next() {
                return "unused";
            }
        };
        // -----------------------------------------------------------------
        // 14. Iterator whose next() throws IllegalArgumentException
        // -----------------------------------------------------------------
        Iterable<String> iterNextThrowing = () -> new Iterator<>() {

            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public String next() {
                throw new IllegalArgumentException("next failure");
            }
        };
        // -----------------------------------------------------------------
        // 15. Iterable containing an empty string – internal validation throws IllegalArgumentException
        // -----------------------------------------------------------------
        Iterable<String> iterableEmptyString = List.of("");
        // -----------------------------------------------------------------
        // 16. Iterator yielding a non‑String element (Integer) – ClassCastException expected
        // -----------------------------------------------------------------
        Iterable<String> iterNonStringElement = () -> new Iterator<>() {

            private boolean delivered = false;

            @Override
            public boolean hasNext() {
                return !delivered;
            }

            @Override
            public String next() {
                delivered = true;
                // The raw type cast will cause a ClassCastException inside KeyMap.find()
                @SuppressWarnings("unchecked")
                String value = (String) (Object) Integer.valueOf(42);
                return value;
            }
        };
        // -----------------------------------------------------------------
        // Assemble all arguments
        // -----------------------------------------------------------------
        return Stream.of(// 1. Empty iterable → false
        Arguments.of("Empty iterable – no root value on root node", emptyIterable, NO_OP, null, false), // 2. Non‑existent path → false
        Arguments.of("Path does not exist – find returns null", nonExistentPath, NO_OP, null, false), // 3. Existing path without root value → false
        Arguments.of("Existing path without root value", pathNoRoot, setupPathNoRoot, null, false), // 4. Existing path with root value → true
        Arguments.of("Existing path with root value", pathNoRoot, setupPathWithRoot, null, true), // 5. Null iterable → NPE
        Arguments.of("Null iterable argument", nullIterable, NO_OP, NullPointerException.class, null), // 6. Single element with root value → true
        Arguments.of("Single element iterable with root value", singleKey, setupSingleKey, null, true), // 7. Iterable containing null element → NPE
        Arguments.of("Iterable contains a null element", iterableWithNullElement, NO_OP, NullPointerException.class, null), // 8. Duplicate keys with root value → true
        Arguments.of("Duplicate keys forming a valid path with root value", duplicateKeys, setupDuplicate, null, true), // 9. Longer path than map depth → false
        Arguments.of("Iterable longer than map depth", longerPath, setupLongerPath, null, false), //10. Custom iterable that throws RuntimeException on second next()
        Arguments.of("Custom iterable throwing RuntimeException on second next()", customIterableThrowing, NO_OP, RuntimeException.class, null), //11. Iterable whose iterator() throws NPE
        Arguments.of("Iterable whose iterator() throws NullPointerException", iterThrowingOnIterator, NO_OP, NullPointerException.class, null), //12. Iterable returning null iterator → NPE
        Arguments.of("Iterable returning null iterator", iterReturningNullIterator, NO_OP, NullPointerException.class, null), //13. Iterator whose hasNext() throws IllegalStateException
        Arguments.of("Iterator whose hasNext() throws IllegalStateException", iterHasNextThrowing, NO_OP, IllegalStateException.class, null), //14. Iterator whose next() throws IllegalArgumentException
        Arguments.of("Iterator whose next() throws IllegalArgumentException", iterNextThrowing, NO_OP, IllegalArgumentException.class, null), //15. Iterable containing empty string → IllegalArgumentException
        Arguments.of("Iterable contains an empty string key", iterableEmptyString, NO_OP, IllegalArgumentException.class, null), //16. Iterator yielding non‑String element → ClassCastException
        Arguments.of("Iterator yields a non‑String element (ClassCastException)", iterNonStringElement, NO_OP, ClassCastException.class, null));
    }

    /**
     * Simple positive case – the iterable points to a node that has a root value.
     */
    @Test
    void hasRootValue_whenPathExistsAndHasRootValue_returnsTrue() {
        // given
        rootMap.findOrAdd("root", "foo", "bar").putRootValue("baz");
        // when
        Iterable<String> path = List.of("root", "foo", "bar");
        boolean result = rootMap.hasRootValue(path);
        // then
        assertTrue(result, "Expected hasRootValue to be true for an existing path with a root value");
    }

    /**
     * Path exists but no root value has been set – should return false.
     */
    @Test
    void hasRootValue_whenPathExistsWithoutRootValue_returnsFalse() {
        // given
        // create intermediate nodes only
        // no putRootValue
        rootMap.findOrAdd("root", "foo", "bar");
        // when
        Iterable<String> path = List.of("root", "foo", "bar");
        boolean result = rootMap.hasRootValue(path);
        // then
        assertFalse(result, "Expected hasRootValue to be false when the node exists but has no root value");
    }

    /**
     * Path does not exist at all – should return false.
     */
    @Test
    void hasRootValue_whenPathDoesNotExist_returnsFalse() {
        // given – map is empty
        // when
        Iterable<String> path = List.of("non", "existent", "path");
        boolean result = rootMap.hasRootValue(path);
        // then
        assertFalse(result, "Expected hasRootValue to be false for a non‑existent path");
    }

    /**
     * Wild‑card segment – the method should resolve the wildcard and report true if any matching node has a root value.
     */
    @Test
    void hasRootValue_withWildcard_returnsTrueIfMatchHasRootValue() {
        // given
        // add a wildcard node with a root value
        rootMap.findOrAdd("root", "foo", "*").putRootValue("wildcardValue");
        // when – use a concrete key that matches the wildcard
        Iterable<String> path = List.of("root", "foo", "anyKey");
        boolean result = rootMap.hasRootValue(path);
        // then
        assertTrue(result, "Wildcard should resolve and report true when a matching node has a root value");
    }

    /**
     * Wild‑card segment – when the concrete key matches a wildcard node that does NOT have a root value,
     * the method should return false.
     */
    @Test
    void hasRootValue_withWildcardButNoRootValue_returnsFalse() {
        // given
        // create a wildcard node but do NOT set a root value
        rootMap.findOrAdd("root", "foo", "*");
        // when
        Iterable<String> path = List.of("root", "foo", "something");
        boolean result = rootMap.hasRootValue(path);
        // then
        assertFalse(result, "Wildcard node without a root value should cause hasRootValue to return false");
    }

    /**
     * Empty segment (a trailing dot) – the implementation treats it as an empty key segment.
     * According to the existing tests, such a path should not have a root value.
     */
    @Test
    void hasRootValue_withEmptySegment_returnsFalse() {
        // given
        rootMap.findOrAdd("root", "foo", "*").putRootValue("bar");
        // when – note the empty segment after the trailing dot
        Iterable<String> path = List.of("root", "foo", "");
        boolean result = rootMap.hasRootValue(path);
        // then
        assertFalse(result, "An empty segment should not be considered a valid path with a root value");
    }

    /**
     * Verify that the method works with a mutable {@link ArrayDeque} as the {@link Iterable}.
     */
    @Test
    void hasRootValue_withArrayDequeIterable_returnsTrue() {
        // given
        rootMap.findOrAdd("a", "b", "c").putRootValue("value");
        Deque<String> deque = new ArrayDeque<>();
        deque.add("a");
        deque.add("b");
        deque.add("c");
        // when
        boolean result = rootMap.hasRootValue(deque);
        // then
        assertTrue(result);
    }

    /**
     * Executes all scenarios described in the JSON test matrix.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a short description (used by JUnit for reporting)</li>
     *   <li>the {@link Iterable} to pass to {@code hasRootValue}</li>
     *   <li>a {@link Consumer} that prepares {@code rootMap} for the scenario</li>
     *   <li>the expected exception type (null if no exception is expected)</li>
     *   <li>the expected boolean result (ignored when an exception is expected)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("hasRootValueTestCases")
    void hasRootValue_parameterised(String description, Iterable<String> iterable, Consumer<KeyMap<String>> mapSetup, Class<? extends Throwable> expectedException, Boolean expectedResult) {
        // Prepare the map according to the scenario
        mapSetup.accept(rootMap);
        if (expectedException != null) {
            // The call is expected to throw
            assertThrows(expectedException, () -> rootMap.hasRootValue(iterable), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            // Normal boolean outcome
            boolean actual = rootMap.hasRootValue(iterable);
            assertEquals(expectedResult, actual, () -> "Unexpected result for case: " + description);
        }
    }
}