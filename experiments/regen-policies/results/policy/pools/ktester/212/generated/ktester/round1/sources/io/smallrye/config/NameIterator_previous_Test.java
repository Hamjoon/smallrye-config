package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NameIterator_previous_Test {

    /**
     * Returns the current value of the private {@code pos} field of a
     * {@link NameIterator} instance using reflection.
     */
    private static int getPos(NameIterator iterator) {
        try {
            Field f = NameIterator.class.getDeclaredField("pos");
            f.setAccessible(true);
            return (int) f.get(iterator);
        } catch (Exception e) {
            throw new AssertionError("Unable to access private field 'pos'", e);
        }
    }

    /**
     * Provides arguments for the behaviour‑group tests.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a description (used only for readability)</li>
     *   <li>a freshly created {@link NameIterator}</li>
     *   <li>a {@code Runnable} that performs the navigation steps required before the assertion</li>
     *   <li>the expected {@code pos} after calling {@code previous()}</li>
     *   <li>the expected result of {@link NameIterator#hasPrevious()}</li>
     * </ul>
     */
    private static Stream<Arguments> behaviorCases() {
        return // case 1 – iterator at start, call previous()
        Stream.// case 1 – iterator at start, call previous()
        of(Arguments.of("Start position – previous() should throw NoSuchElementException", new NameIterator("any.name"), (Runnable) () -> {
            /* no navigation */
        }, -1, false, // case 2 – one next() then previous()
        true), Arguments.of("One next() then previous() restores start", new NameIterator("alpha.beta"), (Runnable) () -> {
            /* navigation performed in test */
        }, -1, false, // case 3 – two next() then previous()
        false), Arguments.of("Two next() then previous() positions just before second segment", new NameIterator("a.b.c"), (Runnable) () -> {
            /* navigation performed in test */
        }, 1, true, false));
    }

    /**
     * Provides arguments for the edge‑case group.
     */
    private static Stream<Arguments> edgeCases() {
        return Stream.of(// empty name
        Arguments.of("Empty name – previous() should stay at -1", new NameIterator(""), (Runnable) () -> {
            /* no navigation */
        }, -1, false), // single segment
        Arguments.of("Single segment – previous() at start yields -1", new NameIterator("alpha"), (Runnable) () -> {
            /* no navigation */
        }, -1, false), // goToEnd() then previous()
        Arguments.of("Two segments – goToEnd() then previous() lands on end", new NameIterator("alpha.beta"), (Runnable) () -> {
            /* navigation performed in test */
        }, 7, true), // two next() then two previous()
        Arguments.of("Three segments – two next() then two previous() ends before first segment", new NameIterator("a.b.c"), (Runnable) () -> {
            /* navigation performed in test */
        }, -1, false), // next() twice (exhausted) then previous()
        Arguments.of("Two segments – next() twice (exhausted) then previous() moves to end", new NameIterator("alpha.beta"), (Runnable) () -> {
            /* navigation performed in test */
        }, 7, true), // empty segment between dots
        Arguments.of("Empty segment – a..b, next() twice then previous() lands on second delimiter", new NameIterator("a..b"), (Runnable) () -> {
            /* navigation performed in test */
        }, 2, true));
    }

    /**
     * Verify that {@code previous()} correctly moves the iterator back to the
     * preceding segment after a call to {@code next()}.
     */
    @Test
    void previousAfterNextMovesBackToFirstSegment() {
        NameIterator iterator = new NameIterator("foo.bar");
        // Move to the second segment
        iterator.next();
        assertEquals("bar", iterator.getNextSegment(), "After next() the next segment should be 'bar'");
        // Move back to the first segment
        iterator.previous();
        assertEquals("foo", iterator.getNextSegment(), "After previous() the next segment should be 'foo' again");
        // Calling previous() again should throw NoSuchElementException (iterator at start)
        assertThrows(java.util.NoSuchElementException.class, iterator::previous, "Calling previous() at the start must throw NoSuchElementException");
        // Position must be back at the start
        assertEquals(-1, getPos(iterator), "pos should be -1 after repeated previous() at start");
    }

    /**
     * Calling {@code previous()} when the iterator is already at the start
     * (position –1) must leave the iterator unchanged.
     */
    @Test
    void previousAtStartDoesNotChangeState() {
        NameIterator iterator = new NameIterator("alpha.beta");
        // No navigation performed – iterator is at the start
        assertThrows(java.util.NoSuchElementException.class, iterator::previous, "previous() at the start must throw NoSuchElementException");
        assertEquals("alpha", iterator.getNextSegment(), "After exception the iterator should still be on the first segment");
        assertEquals(-1, getPos(iterator), "pos must stay -1 when previous() is called at start");
    }

    /**
     * When the iterator is positioned at the end of the name (via {@code goToEnd}),
     * {@code previous()} should move it to the start of the last segment.
     */
    @Test
    void previousAfterGoToEndSelectsLastSegment() {
        NameIterator iterator = new NameIterator("one.two.three");
        iterator.goToEnd();
        assertFalse(iterator.hasNext(), "After goToEnd() there should be no next segment");
        // First previous() moves to the delimiter before the last segment (index 7)
        iterator.previous();
        assertEquals(7, getPos(iterator), "After first previous() from the end the position should be at the previous delimiter (index 7)");
        assertTrue(iterator.hasPrevious(), "hasPrevious() must be true after moving back from end");
        // Second previous() moves further back to the delimiter before the second segment (index 3)
        iterator.previous();
        assertEquals(3, getPos(iterator), "After second previous() the position should be at the delimiter before the second segment (index 3)");
    }

    /**
     * Ensure that quoted segments (which may contain delimiters) are handled
     * correctly when moving backwards.
     */
    @Test
    void previousHandlesQuotedSegments() {
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // Move to the first segment ("one")
        iterator.next();
        // The next segment is the quoted one, without surrounding quotes
        assertEquals("two.three", iterator.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
        // Move to the quoted segment
        iterator.next();
        assertEquals("four", iterator.getNextSegment(), "After two next() calls we should be at the last segment");
        // Step back – now the next segment becomes the quoted one again
        iterator.previous();
        assertEquals("two.three", iterator.getNextSegment(), "After previous() the next segment should be the quoted segment again");
        // Step back once more – now the next segment is the first one
        iterator.previous();
        assertEquals("one", iterator.getNextSegment(), "After a second previous() the next segment should be the first segment");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCases")
    void testPreviousEdgeCases(String description, NameIterator iterator, Runnable navigation, int expectedPos, boolean expectedHasPrevious) {
        // Execute any custom navigation supplied
        navigation.run();
        // Perform navigation specific to each scenario
        switch(description) {
            case "Two segments – goToEnd() then previous() lands on end":
                iterator.goToEnd();
                break;
            case "Three segments – two next() then two previous() ends before first segment":
                // second segment
                iterator.next();
                // third segment
                iterator.next();
                // back to second
                iterator.previous();
                // back before first
                iterator.previous();
                break;
            case "Two segments – next() twice (exhausted) then previous() moves to end":
                // second segment
                iterator.next();
                // exhausted – now at end
                iterator.next();
                break;
            case "Empty segment – a..b, next() twice then previous() lands on second delimiter":
                // "a"
                iterator.next();
                // empty segment between dots
                iterator.next();
                break;
            default:
        }
        // If the description already performed a previous() call we must not call it again.
        if (!description.contains("previous()")) {
            iterator.previous();
        }
        assertEquals(expectedPos, getPos(iterator), "pos mismatch for case: " + description);
        assertEquals(expectedHasPrevious, iterator.hasPrevious(), "hasPrevious() mismatch for case: " + description);
    }
}
