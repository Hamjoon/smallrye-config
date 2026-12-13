package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class NameIterator_goToStart_Test {

    private static final String TEST_NAME = "alpha.beta.gamma";

    private NameIterator iterator;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor accepting the full name is part of the public API.
        iterator = new NameIterator(TEST_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        iterator = null;
    }

    @Test
    void goToStartResetsPositionToBeginning() {
        // Move the iterator forward two segments.
        assertEquals("alpha", iterator.getNextSegment(), "First call to getNextSegment() must return the first segment");
        // advance to second segment
        iterator.next();
        assertEquals("beta", iterator.getNextSegment(), "After next(), getNextSegment() must return the second segment");
        // advance to third segment (end)
        iterator.next();
        // Verify we are not at the start.
        assertNotEquals(-1, iterator.getPosition(), "Position should not be -1 before calling goToStart()");
        // Reset to start.
        iterator.goToStart();
        // After resetting, position must be -1.
        assertEquals(-1, iterator.getPosition(), "goToStart() should set the internal position to -1");
        // The next segment should be the first one again.
        assertEquals("alpha", iterator.getNextSegment(), "After goToStart(), getNextSegment() must return the first segment");
    }

    @Test
    void goToStartWhenAlreadyAtStartHasNoSideEffect() {
        // The iterator is freshly created, therefore already at start (pos == -1).
        assertEquals(-1, iterator.getPosition(), "Newly created iterator should start with position -1");
        // Call goToStart – should keep the same state.
        iterator.goToStart();
        // Position must still be -1.
        assertEquals(-1, iterator.getPosition(), "Calling goToStart() when already at start must leave position unchanged");
        // The first segment must still be returned.
        assertEquals("alpha", iterator.getNextSegment(), "First segment should still be returned after redundant goToStart()");
    }

    @Test
    void goToStartAfterIteratingToEndAllowsIterationFromBeginningAgain() {
        // Iterate to the end of the name.
        while (iterator.hasNext()) {
            iterator.next();
        }
        assertFalse(iterator.hasNext(), "Iterator should be at the end after consuming all segments");
        // Reset to start.
        iterator.goToStart();
        // Verify we can iterate again from the beginning.
        assertEquals("alpha", iterator.getNextSegment(), "After resetting, the first segment must be returned again");
        iterator.next();
        assertEquals("beta", iterator.getNextSegment(), "Second segment must be returned after resetting and moving once");
        iterator.next();
        assertEquals("gamma", iterator.getNextSegment(), "Third segment must be returned after resetting and moving twice");
    }

    @ParameterizedTest(name = "Calling goToStart() {0} times leaves position at -1")
    @ValueSource(ints = { 1, 2, 5, 10 })
    void goToStartIsIdempotentWhenCalledMultipleTimes(int repetitions) {
        // Ensure we start from a non‑initial state.
        // move to first delimiter
        iterator.next();
        // move to second delimiter
        iterator.next();
        assertNotEquals(-1, iterator.getPosition(), "Pre‑condition: iterator should not be at start before the test");
        // Call goToStart repeatedly.
        for (int i = 0; i < repetitions; i++) {
            iterator.goToStart();
        }
        // Verify the final state.
        assertEquals(-1, iterator.getPosition(), "After multiple goToStart() calls the position must be -1");
        assertEquals("alpha", iterator.getNextSegment(), "After resetting, the first segment must be returned");
    }

    @Test
    void goToStartAfterGoToEndResetsPosition() {
        // Move the iterator to the very end using the public API.
        iterator.goToEnd();
        // Sanity check – we are indeed at the end.
        assertFalse(iterator.hasNext(), "After goToEnd() there should be no next segment");
        // Now reset.
        iterator.goToStart();
        // Position must be back to the initial state.
        assertEquals(-1, iterator.getPosition(), "goToStart() after goToEnd() must set position to -1");
        // The first segment must be available again.
        assertEquals("alpha", iterator.getNextSegment(), "First segment must be returned after resetting from the end");
    }
}
