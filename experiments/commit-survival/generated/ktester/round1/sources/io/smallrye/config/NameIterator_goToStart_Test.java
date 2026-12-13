package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- correct Executable
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class NameIterator_goToStart_Test {

    /**
     * Supplies test data for the "goToStart resets iterator position" group.
     * Each {@code Arguments} contains a description that is used only for
     * readability inside the test method.
     */
    private static Stream<Arguments> resetPositionProvider() {
        return Stream.of(// 1. Immediately after construction
        Arguments.of("a.b.c", (Executable) () -> {
            NameIterator it = new NameIterator("a.b.c");
            it.goToStart();
            assertEquals(-1, it.getPosition(), "Position should be -1 after goToStart");
            assertFalse(it.hasPrevious(), "hasPrevious() must be false at start");
        }), // 2. After a single next()
        Arguments.of("a.b.c", (Executable) () -> {
            NameIterator it = new NameIterator("a.b.c");
            // position 0 (actually after first delimiter, i.e., index 1)
            it.next();
            // The iterator records the index of the delimiter after the segment,
            // therefore after the first next() the position is 1.
            assertEquals(1, it.getPosition(), "Position after one next() should be 1");
            it.goToStart();
            assertEquals(-1, it.getPosition(), "Position after goToStart should be -1");
        }), // 3. After goToEnd()
        Arguments.of("a.b.c", (Executable) () -> {
            NameIterator it = new NameIterator("a.b.c");
            it.goToEnd();
            assertTrue(it.getPosition() > -1, "Position after goToEnd should be > -1");
            it.goToStart();
            assertEquals(-1, it.getPosition(), "Position after goToStart should be -1");
        }), // 4. Calling goToStart() twice
        Arguments.of("a.b.c", (Executable) () -> {
            NameIterator it = new NameIterator("a.b.c");
            it.goToStart();
            // second call – should be idempotent
            it.goToStart();
            assertEquals(-1, it.getPosition(), "Position should stay -1 after two goToStart calls");
        }), // 5. previous() after goToStart throws NoSuchElementException
        Arguments.of("a.b.c", (Executable) () -> {
            NameIterator it = new NameIterator("a.b.c");
            it.goToStart();
            assertThrows(NoSuchElementException.class, it::previous, "previous() must throw when iterator is at the start");
        }));
    }

    /**
     * Supplies test data for the "goToStart after advancing iterator multiple steps" group.
     */
    private static Stream<Arguments> advancedStepsProvider() {
        return Stream.of(// 1. After next() twice
        Arguments.of("a.b.c", (Executable) () -> {
            NameIterator it = new NameIterator("a.b.c");
            // position 0 -> segment "a"
            it.next();
            // position 1 -> segment "b"
            it.next();
            // After two next() calls the iterator's position points to the second delimiter (index 3)
            assertEquals(3, it.getPosition(), "Position after two next() calls should be 3");
            it.goToStart();
            assertEquals(-1, it.getPosition(), "After goToStart position must be -1");
            assertFalse(it.hasPrevious(), "hasPrevious() must be false after reset");
            assertTrue(it.hasNext(), "hasNext() must be true after reset");
            it.next();
            assertEquals("a", it.getPreviousSegment(), "First segment after reset should be 'a'");
        }), // 2. After next(3) on a three‑segment name
        Arguments.of("x.y.z", (Executable) () -> {
            NameIterator it = new NameIterator("x.y.z");
            // move to end (position 5)
            it.next(3);
            // After moving three segments the position is at the end of the string (index 5)
            assertEquals(5, it.getPosition(), "Position after next(3) should be 5");
            it.goToStart();
            assertEquals(-1, it.getPosition(), "After goToStart position must be -1");
            assertFalse(it.hasPrevious(), "hasPrevious() must be false after reset");
            assertTrue(it.hasNext(), "hasNext() must be true after reset");
            it.next();
            assertEquals("x", it.getPreviousSegment(), "First segment after reset should be 'x'");
        }), // 3. previous() throws, then goToStart
        Arguments.of("p.q", (Executable) () -> {
            NameIterator it = new NameIterator("p.q");
            // At start, previous() throws
            assertThrows(NoSuchElementException.class, it::previous, "previous() should throw when at start");
            // goToStart should leave us in the same start state
            it.goToStart();
            assertEquals(-1, it.getPosition(), "Position should remain -1 after goToStart");
            assertFalse(it.hasPrevious(), "hasPrevious() must be false");
            assertTrue(it.hasNext(), "hasNext() must be true");
        }), // 4. Exhaust iterator then reset
        Arguments.of("m.n.o", (Executable) () -> {
            NameIterator it = new NameIterator("m.n.o");
            while (it.hasNext()) {
                it.next();
            }
            // iterator exhausted – position should be at the end of the string (index 5)
            assertEquals(5, it.getPosition(), "Position after exhausting iterator should be end index");
            it.goToStart();
            assertEquals(-1, it.getPosition(), "After goToStart position must be -1");
            assertFalse(it.hasPrevious(), "hasPrevious() must be false after reset");
            assertTrue(it.hasNext(), "hasNext() must be true after reset");
        }), // 5. Double goToStart after reset
        Arguments.of("s.t", (Executable) () -> {
            NameIterator it = new NameIterator("s.t");
            it.goToStart();
            // second call
            it.goToStart();
            assertEquals(-1, it.getPosition(), "Position should stay -1 after two goToStart calls");
            assertFalse(it.hasPrevious(), "hasPrevious() must be false");
            assertTrue(it.hasNext(), "hasNext() must be true");
        }));
    }

    @Test
    void goToStartResetsPosition() {
        NameIterator iterator = new NameIterator("foo.bar");
        // Move forward once – position will be after the first delimiter
        iterator.next();
        assertEquals("bar", iterator.getNextSegment(), "Pre‑condition: next segment should be 'bar'");
        // Reset to start
        iterator.goToStart();
        // Position must be -1 and the next segment should be the first one again
        assertEquals(-1, iterator.getPosition(), "Position should be reset to -1");
        assertEquals("foo", iterator.getNextSegment(), "After goToStart the first segment must be returned");
    }

    @Test
    void goToStartWhenAlreadyAtStartHasNoEffect() {
        NameIterator iterator = new NameIterator("alpha.beta");
        // At creation the iterator is already at the start (pos = -1)
        assertEquals(-1, iterator.getPosition(), "Initial position should be -1");
        // should be a no‑op
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position should remain -1 after goToStart");
        assertEquals("alpha", iterator.getNextSegment(), "First segment must still be 'alpha'");
    }

    @Test
    void goToStartAfterGoingToEndResetsToBeginning() {
        NameIterator iterator = new NameIterator("one.two.three");
        // Move to the very end
        iterator.goToEnd();
        assertEquals(iterator.getName().length(), iterator.getPosition(), "Position should be at the end of the name string");
        // Reset
        iterator.goToStart();
        assertEquals(-1, iterator.getPosition(), "Position should be reset to -1");
        assertEquals("one", iterator.getNextSegment(), "First segment must be 'one' after reset");
    }

    @Test
    void goToStartDoesNotThrowWhenNameContainsQuotes() {
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // move to second segment (quoted)
        iterator.next();
        // move to third segment
        iterator.next();
        // No exception expected when resetting
        assertDoesNotThrow(iterator::goToStart, "goToStart should not throw even with quoted segments");
        assertEquals(-1, iterator.getPosition(), "Position should be -1 after goToStart");
        assertEquals("one", iterator.getNextSegment(), "First segment should be 'one' again");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("resetPositionProvider")
    void goToStartResetsIteratorPosition(String name, Executable testLogic) throws Throwable {
        // The test logic is supplied by the provider; we just execute it.
        testLogic.execute();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("advancedStepsProvider")
    void goToStartAfterMultipleAdvances(String name, Executable testLogic) throws Throwable {
        testLogic.execute();
    }
}
