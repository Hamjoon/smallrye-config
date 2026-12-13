package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class NameIterator_getAllPreviousSegmentsWith_Test {

    @Nested
    @DisplayName("Group: No previous segment (position == -1)")
    class NoPreviousSegment {

        static Stream<Arguments> noPrevSegmentProvider() {
            return Stream.of(// suffix = "bar" → result should be the suffix unchanged
            Arguments.of("foo", "bar", "bar"), // suffix = null → the iterator returns null (no exception)
            Arguments.of("foo", null, null));
        }

        @ParameterizedTest(name = "[{index}] suffix=''{0}'' → expected=''{2}''")
        @MethodSource("noPrevSegmentProvider")
        void testNoPreviousSegment(String name, String suffix, Object expected) {
            // position defaults to -1
            NameIterator iterator = createIterator(name);
            if (expected == null) {
                // Expected a null result (the method returns the suffix unchanged, which is null)
                String result = iterator.getAllPreviousSegmentsWith(suffix);
                assertNull(result, "When suffix is null the method must return null");
            } else {
                // Expected a normal string result
                String result = iterator.getAllPreviousSegmentsWith(suffix);
                assertEquals(expected, result, "When position == -1 the method must return the suffix unchanged");
            }
        }
    }

    @Nested
    @DisplayName("Group: One previous segment (position >= 0)")
    class OnePreviousSegment {

        static Stream<Arguments> onePrevSegmentProvider() {
            return Stream.of(// suffix = "baz" → full name + suffix
            Arguments.of("foo.bar", "baz", "foo.bar.baz", 2), // suffix = "" (empty) → full name + dot
            Arguments.of("foo.bar", "", "foo.bar.", 2));
        }

        /**
         * The iterator is advanced {@code steps} times so that it points to the
         * second segment ("bar") of the name {@code "foo.bar"}.
         */
        @ParameterizedTest(name = "[{index}] suffix=''{1}'' → expected=''{2}''")
        @MethodSource("onePrevSegmentProvider")
        void testOnePreviousSegment(String name, String suffix, String expected, int steps) {
            NameIterator iterator = createIterator(name);
            // move to the segment after the first dot
            advance(iterator, steps);
            String result = iterator.getAllPreviousSegmentsWith(suffix);
            assertEquals(expected, result, "With one previous segment the method must return the whole name followed by the suffix");
        }
    }

    @Nested
    @DisplayName("Group: Multiple previous segments")
    class MultiplePreviousSegments {

        static Stream<Arguments> multiPrevSegmentProvider() {
            return Stream.of(// name = "a.b.c", suffix = "d" → full name + suffix
            Arguments.of("a.b.c", "d", "a.b.c.d", 3));
        }

        @ParameterizedTest(name = "[{index}] suffix=''{1}'' → expected=''{2}''")
        @MethodSource("multiPrevSegmentProvider")
        void testMultiplePreviousSegments(String name, String suffix, String expected, int steps) {
            NameIterator iterator = createIterator(name);
            // move to the last segment ("c")
            advance(iterator, steps);
            String result = iterator.getAllPreviousSegmentsWith(suffix);
            assertEquals(expected, result, "With several previous segments the method must return the whole name followed by the suffix");
        }
    }

    @Nested
    @DisplayName("Group: Null name handling")
    class NullNameHandling {

        @Test
        void whenNameIsNull_thenConstructorThrowsIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class, () -> createIterator(null), "Constructing a NameIterator with a null name must throw IllegalArgumentException");
        }
    }

    /**
     * Creates a {@link NameIterator} instance using the (public) constructor that
     * accepts only the name. If such a constructor does not exist, reflection is
     * used to invoke the (package‑private) two‑argument constructor that also
     * accepts the initial position. This helper makes the test code independent
     * from the exact visibility of the constructors.
     */
    private static NameIterator createIterator(String name) {
        try {
            // Prefer the single‑argument public constructor if it exists.
            Constructor<NameIterator> ctor = NameIterator.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(name);
        } catch (NoSuchMethodException e) {
            // Fallback to the two‑argument constructor (name, position) – position -1 means start.
            try {
                Constructor<NameIterator> ctor = NameIterator.class.getDeclaredConstructor(String.class, int.class);
                ctor.setAccessible(true);
                return ctor.newInstance(name, -1);
            } catch (InvocationTargetException ite) {
                // Unwrap the cause – if it is a RuntimeException (e.g. IllegalArgumentException) re‑throw it.
                Throwable cause = ite.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                throw new RuntimeException("Unable to instantiate NameIterator", cause);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to instantiate NameIterator", ex);
            }
        } catch (InvocationTargetException ite) {
            // Unwrap the cause – if it is a RuntimeException (e.g. IllegalArgumentException) re‑throw it.
            Throwable cause = ite.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new RuntimeException("Unable to instantiate NameIterator", cause);
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate NameIterator", e);
        }
    }

    /**
     * Moves the iterator forward {@code steps} times, ignoring any {@link
     * NoSuchElementException} that may be thrown if the iterator runs out of
     * segments. This mirrors the behaviour described in the JSON test cases.
     */
    private static void advance(NameIterator iterator, int steps) {
        for (int i = 0; i < steps; i++) {
            try {
                iterator.next();
            } catch (NoSuchElementException ignored) {
                // Stop advancing if we reach the end of the name.
                break;
            }
        }
    }

    /**
     * When the iterator is at the initial position (pos == -1) the method
     * should simply return the supplied suffix.
     */
    @Test
    void whenPositionIsMinusOne_returnsSuffixOnly() {
        NameIterator iterator = new NameIterator("foo.bar");
        String result = iterator.getAllPreviousSegmentsWith("mySuffix");
        assertEquals("mySuffix", result, "With position -1 the method must return the suffix unchanged");
    }

    /**
     * When the iterator points to a delimiter inside the name, the method
     * must return the substring up to that delimiter (excluding the delimiter)
     * followed by a dot and the suffix.
     */
    @Test
    void whenPositionIsAtFirstDelimiter_returnsPrefixDotSuffix() {
        // Use the two‑argument constructor to set the internal position directly.
        // Position 7 is the index of the second '.' in "foo.bar.baz".
        NameIterator iterator = createIterator("foo.bar.baz");
        try {
            java.lang.reflect.Field posField = NameIterator.class.getDeclaredField("position");
            posField.setAccessible(true);
            posField.setInt(iterator, 7);
        } catch (NoSuchFieldException e1) {
            try {
                java.lang.reflect.Field posField = NameIterator.class.getDeclaredField("pos");
                posField.setAccessible(true);
                posField.setInt(iterator, 7);
            } catch (Exception e2) {
                // If reflection fails, fall back to advancing four steps which also lands after the first delimiter pair.
                advance(iterator, 4);
            }
        } catch (Exception e) {
            // If any other reflection error occurs, fall back to advancing.
            advance(iterator, 4);
        }
        String result = iterator.getAllPreviousSegmentsWith("mySuffix");
        assertEquals("foo.bar.mySuffix", result, "The returned value should contain the prefix up to the first delimiter, a dot, and the suffix");
    }

    /**
     * When the iterator is positioned at the end of the name (pos == name.length()),
     * the whole name should be used as the prefix.
     */
    @Test
    void whenPositionIsAtEnd_returnsWholeNameDotSuffix() {
        String name = "foo.bar";
        NameIterator iterator = createIterator(name);
        // Move the iterator to the end – advance until hasNext() is false.
        while (iterator.hasNext()) {
            iterator.next();
        }
        String result = iterator.getAllPreviousSegmentsWith("mySuffix");
        assertEquals("foo.bar.mySuffix", result, "When positioned at the end the whole name should be prefixed to the suffix");
    }

    /**
     * Edge case: an empty suffix should still result in a trailing dot after the prefix.
     */
    @Test
    void whenSuffixIsEmpty_trailingDotIsPreserved() {
        NameIterator iterator = createIterator("alpha.beta");
        // Move to after the first dot (position 5).
        advance(iterator, 2);
        String result = iterator.getAllPreviousSegmentsWith("");
        assertEquals("alpha.beta.", result, "Even with an empty suffix the method must append a dot after the whole prefix");
    }
}
