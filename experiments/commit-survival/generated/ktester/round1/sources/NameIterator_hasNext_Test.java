package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_hasNext_Test {

    private NameIterator iterator;

    /**
     * Maximum length used by some tests – the real library uses a configurable value.
     */
    static final int MAX_LENGTH = 256; // only used for readability in this test class

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh iterator for each test that needs a default instance
        iterator = new NameIterator("foo.bar");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        iterator = null;
    }

    /**
     * Provides arguments for the normal {@code hasNext} behaviour tests.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the name string to initialise the iterator with,
     *   <li>an array of method names to invoke before the assertion,
     *   <li>the expected boolean result,
     *   <li>a description used in the test name.
     * </ul>
     */
    private static Stream<Arguments> hasNextProvider() {
        return Stream.of(
                Arguments.of("", new String[]{}, false,
                        "Empty name string: iterator starts at position 0, which is not less than length (0)"),
                Arguments.of("config", new String[]{}, true,
                        "Non‑empty name, iterator at start (pos = 0)"),
                Arguments.of("a", new String[]{"next"}, false,
                        "Single‑character name, after one call to next()"),
                Arguments.of("segment1.segment2", new String[]{"next"}, true,
                        "Multi‑segment name, after moving one character forward"),
                Arguments.of("x".repeat(NameIterator.MAX_LENGTH - 1), new String[]{"goToStart"}, true,
                        "Name length is MAX_LENGTH‑1, at start position 0"),
                Arguments.of("x".repeat(NameIterator.MAX_LENGTH), new String[]{"goToEnd"}, false,
                        "Name length equals MAX_LENGTH, after goToEnd()"),
                Arguments.of("partial", new String[]{"next", "next", "previous"}, true,
                        "Move forward two characters then back one")
        );
    }

    @Test
    void hasNextReturnsTrueForNonEmptyName() {
        NameIterator ni = new NameIterator("a.b.c");
        assertTrue(ni.hasNext(),
                "hasNext() should be true when the iterator is positioned before the first segment");
    }

    @Test
    void hasNextReturnsFalseForEmptyName() {
        NameIterator ni = new NameIterator("");
        assertFalse(ni.hasNext(),
                "hasNext() should be false for an empty name");
    }

    @Test
    void hasNextBecomesFalseAfterIteratingThroughAllSegments() {
        NameIterator ni = new NameIterator("one.two");
        // first segment
        assertEquals("one", ni.getNextSegment());
        // move to next segment
        ni.next();
        assertEquals("two", ni.getNextSegment());
        // move past the last segment
        ni.next();
        assertFalse(ni.hasNext(),
                "hasNext() should be false after the iterator has passed the final segment");
    }

    @Test
    void hasNextWhenStartedAtEndIsFalse() {
        // Constructor with (String, boolean startAtEnd) is part of the original library
        NameIterator ni = new NameIterator("alpha.beta", true);
        assertFalse(ni.hasNext(),
                "hasNext() should be false when the iterator is constructed to start at the end");
    }

    @Test
    void hasNextWithExplicitPositionAtDelimiter() {
        // Position 1 is the '.' delimiter in "x.y"
        NameIterator ni = new NameIterator("x.y", 1);
        // At a delimiter the iterator still has characters ahead
        assertTrue(ni.hasNext(),
                "hasNext() should be true when positioned on a delimiter and there are characters after it");
        // Advance to the next segment and verify behaviour
        ni.next();
        assertEquals("y", ni.getNextSegment());
        assertFalse(ni.hasNext(),
                "hasNext() should be false after the final segment has been consumed");
    }

    @Test
    void hasNextUsingPreinitialisedField() {
        // iterator is initialised in @BeforeEach as "foo.bar"
        assertTrue(iterator.hasNext(),
                "The pre‑initialised iterator should report true before any navigation");
        // move to "bar"
        iterator.next();
        assertTrue(iterator.hasNext(),
                "hasNext() should still be true when positioned at the start of the last segment");
        // move past "bar"
        iterator.next();
        assertFalse(iterator.hasNext(),
                "After consuming the last segment, hasNext() must return false");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("hasNextProvider")
    void hasNextParameterized(String name, String[] preCalls, boolean expected, String description) {
        NameIterator ni = new NameIterator(name);
        for (String call : preCalls) {
            switch (call) {
                case "next":
                    ni.next();
                    break;
                case "previous":
                    ni.previous();
                    break;
                case "goToStart":
                    ni.goToStart();
                    break;
                case "goToEnd":
                    ni.goToEnd();
                    break;
                default:
                    fail("Unsupported preCall method: " + call);
            }
        }
        assertEquals(expected, ni.hasNext(),
                () -> "hasNext() returned unexpected result for case: " + description);
    }

    @Test
    void hasNextThrowsNullPointerExceptionWhenNameIsNull() throws Exception {
        // Initialise with a non‑null name first
        NameIterator ni = new NameIterator("any");
        // Use reflection to set the private 'name' field to null
        Field nameField = NameIterator.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(ni, null);
        // The call should now throw NPE because name.length() is evaluated inside hasNext()
        assertThrows(NullPointerException.class, ni::hasNext,
                "Calling hasNext() when internal 'name' is null must throw NullPointerException");
    }
}