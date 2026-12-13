package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_2_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current implementation
        map = null;
    }

    /**
     * Provides a series of scenarios where {@code hasRootValue} should return a boolean.
     * Each scenario contains:
     * <ul>
     *   <li>the iterable to query,</li>
     *   <li>the expected boolean result,</li>
     *   <li>a textual description (used for the test name),</li>
     *   <li>a map‑setup lambda that prepares the {@link KeyMap} before the call.</li>
     * </ul>
     */
    private static Stream<Arguments> provideHasRootValueBooleanScenarios() {
        Consumer<KeyMap<String>> NO_OP = m -> {
        };
        return Stream.of(// 1. Existing path with a root value → true
        Arguments.of(List.of("config", "database", "url"), true, "Existing path with root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("config", "database", "url").putRootValue("jdbc:h2:mem")), // 2. Existing path without a root value → false
        Arguments.of(List.of("config", "database", "username"), false, "Existing path without root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("config", "database", "username")), // 3. Non‑existent path → false
        Arguments.of(List.of("nonexistent", "path"), false, "Non‑existent path", NO_OP), // 4. Empty iterable, root has a value → true
        Arguments.of(Collections.emptyList(), true, "Empty iterable, root has root value", (Consumer<KeyMap<String>>) m -> m.putRootValue("rootValue")), // 5. Empty iterable, root has no value → false
        Arguments.of(Collections.emptyList(), false, "Empty iterable, root has no root value", NO_OP), // 6. Single‑element path with root value → true
        Arguments.of(List.of("config"), true, "Single element path with root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("config").putRootValue("cfg")), // 7. Single‑element path exists but no root value → false
        Arguments.of(List.of("config", "missing"), false, "Path exists but final node has no root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("config", "missing")), // 8. Empty string key with root value → true
        Arguments.of(List.of(""), true, "Empty string key with root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("").putRootValue("empty")));
    }

    /**
     * Provides iterables that trigger various exceptions when {@code hasRootValue}
     * attempts to obtain an {@link Iterator} or iterate over it.
     */
    private static Stream<Arguments> provideHasRootValueExceptionScenarios() {
        // 1. Iterable whose iterator() throws IllegalStateException
        Iterable<String> iterableThrowsOnIterator = () -> {
            throw new IllegalStateException("iterator() failure");
        };
        // 2. Iterable whose iterator() returns null
        Iterable<String> iterableWithNullIterator = () -> null;
        // 3. Iterator whose hasNext() throws ConcurrentModificationException
        Iterable<String> iteratorThrowsOnHasNext = () -> new Iterator<String>() {

            @Override
            public boolean hasNext() {
                throw new ConcurrentModificationException("hasNext() failure");
            }

            @Override
            public String next() {
                return null;
            }
        };
        // 4. Iterator whose next() throws NoSuchElementException
        Iterable<String> iteratorThrowsOnNext = () -> new Iterator<String>() {

            private boolean first = true;

            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public String next() {
                if (first) {
                    first = false;
                    throw new NoSuchElementException("next() failure");
                }
                return "unused";
            }
        };
        // 5. Iterable declared as Iterable<String> but yields Integer objects → ClassCastException
        @SuppressWarnings("unchecked")
        Iterable<String> iterableWithNonStringElements = (Iterable<String>) (Iterable) () -> new Iterator() {

            private boolean delivered = false;

            @Override
            public boolean hasNext() {
                return !delivered;
            }

            @Override
            public Object next() {
                delivered = true;
                // Integer, not String
                return 42;
            }
        };
        return Stream.of(Arguments.of(iterableThrowsOnIterator, IllegalStateException.class), Arguments.of(iterableWithNullIterator, NullPointerException.class), Arguments.of(iteratorThrowsOnHasNext, ConcurrentModificationException.class), Arguments.of(iteratorThrowsOnNext, NoSuchElementException.class), Arguments.of(iterableWithNonStringElements, ClassCastException.class));
    }

    @Test
    void hasRootValue_whenPathExists_returnsTrue() {
        // given
        map.findOrAdd("root", "foo").putRootValue("value");
        // when
        boolean result = map.hasRootValue(List.of("root", "foo"));
        // then
        assertTrue(result, "hasRootValue should return true for an existing root value");
    }

    @Test
    void hasRootValue_whenPathDoesNotExist_returnsFalse() {
        // given – map is empty (no values added)
        // when
        boolean result = map.hasRootValue(List.of("non", "existent"));
        // then
        assertFalse(result, "hasRootValue should return false for a non‑existent path");
    }

    @Test
    void hasRootValue_whenPathExistsButNoRootValue_returnsFalse() {
        // given – create intermediate nodes without a root value
        // no putRootValue call
        map.findOrAdd("root", "intermediate");
        // when
        boolean result = map.hasRootValue(List.of("root", "intermediate"));
        // then
        assertFalse(result, "hasRootValue should return false when the node exists but has no root value");
    }

    @Test
    void hasRootValue_withWildcard_returnsTrue() {
        // given – a wildcard entry that matches any sub‑key
        map.findOrAdd("root", "*").putRootValue("wildcard");
        // when – query a concrete sub‑key that matches the wildcard
        boolean result = map.hasRootValue(List.of("root", "anyKey"));
        // then
        assertTrue(result, "hasRootValue should return true when a wildcard entry matches the iterable");
    }

    @Test
    void hasRootValue_withEmptyIterable_returnsFalse() {
        // given – root map does not have a root value set
        // (if a root value were set, the expectation would be true)
        // when
        boolean result = map.hasRootValue(Collections.emptyList());
        // then
        assertFalse(result, "hasRootValue should return false for an empty iterable when root has no value");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideHasRootValueBooleanScenarios")
    void hasRootValue_booleanScenarios(Iterable<String> iterable, boolean expected, String description, Consumer<KeyMap<String>> mapSetup) {
        // given – configure the map according to the scenario
        mapSetup.accept(map);
        // when
        boolean result = map.hasRootValue(iterable);
        // then
        assertEquals(expected, result, () -> String.format("Scenario \"%s\" expected %s but got %s", description, expected, result));
    }

    @ParameterizedTest(name = "{index}: expecting {1}")
    @MethodSource("provideHasRootValueExceptionScenarios")
    void hasRootValue_exceptionScenarios(Iterable<String> iterable, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> map.hasRootValue(iterable), () -> "Expected " + expectedException.getSimpleName() + " when iterating over supplied iterable");
    }

    @Test
    void hasRootValue_nullIterable_throwsNullPointerException() {
        // Cast null to the specific overload to avoid ambiguity
        assertThrows(NullPointerException.class, () -> map.hasRootValue((Iterable<String>) null), "Passing a null Iterable should throw NullPointerException");
    }

    @Test
    void hasRootValue_iterableContainingNullElement_throwsNullPointerException() {
        List<String> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        listWithNull.add("database");
        assertThrows(NullPointerException.class, () -> map.hasRootValue(listWithNull), "Iterable containing a null element should cause NullPointerException");
    }
}
