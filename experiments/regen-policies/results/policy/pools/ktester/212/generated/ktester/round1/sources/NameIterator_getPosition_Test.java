package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NameIterator_getPosition_Test {

    @Test
    void positionAfterDefaultConstruction_isMinusOne() {
        NameIterator it = new NameIterator("foo.bar");
        assertEquals(-1, it.getPosition(), "When constructed with only the name the initial position must be -1");
    }

    @Test
    void positionWhenStartedAtEnd_isNameLength() {
        String name = "one.two.three";
        NameIterator it = new NameIterator(name, true);
        assertEquals(name.length(), it.getPosition(), "When startAtEnd is true the iterator must be positioned at the end of the name");
    }

    @Test
    void positionWhenExplicitDelimiter_isCorrect() {
        // delimiter '.' is at index 3 in "foo.bar"
        NameIterator it = new NameIterator("foo.bar", 3);
        assertEquals(3, it.getPosition(), "Explicitly passing a delimiter position must be reflected by getPosition()");
    }

    @Test
    void positionAfterCallingNext_movesToDelimiter() {
        NameIterator it = new NameIterator("foo.bar");
        // before any navigation
        assertEquals(-1, it.getPosition());
        // first call to next() should move the iterator to the first delimiter (index 3)
        it.next();
        assertEquals(3, it.getPosition(), "After calling next() the position should be the index of the first '.' delimiter");
    }

    @Test
    void positionAfterNextAndPrevious_returnsToPreviousDelimiter() {
        NameIterator it = new NameIterator("foo.bar.baz");
        // Move to first delimiter
        // pos = 3 (after "foo")
        it.next();
        assertEquals(3, it.getPosition());
        // Move to second delimiter
        // pos = 7 (after "bar")
        it.next();
        assertEquals(7, it.getPosition());
        // Move back to first delimiter
        it.previous();
        assertEquals(3, it.getPosition(), "previous() should restore the iterator to the previous delimiter position");
    }

    @Test
    void positionAfterGoToStartAndGoToEnd_behaveAsExpected() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // go to end
        it.goToEnd();
        assertEquals("alpha.beta.gamma".length(), it.getPosition(), "goToEnd() must set the position to the length of the name");
        // go to start
        it.goToStart();
        assertEquals(-1, it.getPosition(), "goToStart() must reset the position to -1");
    }

    @Test
    void positionAfterMultipleNavigations_isConsistent() {
        NameIterator it = new NameIterator("a.b.c.d");
        // sequence: start -> next -> next -> previous -> next
        assertEquals(-1, it.getPosition());
        // pos = 1 (after 'a')
        it.next();
        assertEquals(1, it.getPosition());
        // pos = 3 (after 'b')
        it.next();
        assertEquals(3, it.getPosition());
        // back to pos = 1
        it.previous();
        assertEquals(1, it.getPosition());
        // forward again to pos = 3
        it.next();
        assertEquals(3, it.getPosition());
    }

    /**
     * Verify that {@code getPosition()} simply returns the current value of the
     * private {@code pos} field, regardless of its content.
     *
     * @param reflectedPos the value we set via reflection
     */
    @ParameterizedTest(name = "[{index}] reflected pos = {0}")
    @CsvSource({ // default‑like value
    "0", // arbitrary positive value
    "5", // negative sentinel used by the iterator
    "-1", // upper bound defined by MAX_LENGTH
    "2048" })
    void directPositionRetrievalViaReflection(int reflectedPos) throws Exception {
        // Use a simple name – the actual content does not matter for this test
        NameIterator it = new NameIterator("dummy");
        // Obtain the private field and make it accessible
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        // Inject the test value
        posField.setInt(it, reflectedPos);
        // The getter must return exactly the value we injected
        assertEquals(reflectedPos, it.getPosition(), "getPosition() should return the value set via reflection");
    }

    @Test
    void positionAfterSingleNext_isGreaterThanInitial() {
        NameIterator it = new NameIterator("x.y");
        // expected -1
        int initial = it.getPosition();
        it.next();
        int afterNext = it.getPosition();
        assertTrue(afterNext > initial, "After invoking next() once, the position must be greater than the initial position");
    }

    @Test
    void positionAfterSecondNext_isGreaterThanAfterFirst() {
        NameIterator it = new NameIterator("a.b.c");
        // first delimiter
        it.next();
        int firstPos = it.getPosition();
        // second delimiter
        it.next();
        int secondPos = it.getPosition();
        assertTrue(secondPos > firstPos, "The position after the second next() must be greater than after the first next()");
    }

    @Test
    void positionAfterNextThenPrevious_returnsToStart() {
        NameIterator it = new NameIterator("p.q");
        // move to first delimiter
        it.next();
        // should return to the start position
        it.previous();
        int pos = it.getPosition();
        // According to the API contract the start position is -1
        assertEquals(-1, pos, "After next() followed by previous(), the iterator should be back at the start (-1)");
    }

    @Test
    void positionAfterGoToEnd_equalsGetNextEnd() {
        NameIterator it = new NameIterator("one.two.three");
        it.goToEnd();
        int pos = it.getPosition();
        int nextEnd = it.getNextEnd();
        assertEquals(nextEnd, pos, "After goToEnd(), getPosition() must equal getNextEnd()");
    }

    @Test
    void positionAfterGoToStart_isAtBeginning() {
        NameIterator it = new NameIterator("alpha.beta");
        // Move somewhere first to ensure goToStart() really resets
        it.next();
        it.goToStart();
        assertEquals(-1, it.getPosition(), "goToStart() must reset the cursor to the beginning (-1)");
    }

    @Test
    void positionNeverExceedsMaxLengthDuringFullTraversal() {
        NameIterator it = new NameIterator("segment1.segment2.segment3.segment4");
        // Walk through the whole name
        while (it.hasNext()) {
            it.next();
        }
        int finalPos = it.getPosition();
        assertTrue(finalPos <= NameIterator.MAX_LENGTH, "Even after traversing the whole name, position must not exceed MAX_LENGTH");
    }
}