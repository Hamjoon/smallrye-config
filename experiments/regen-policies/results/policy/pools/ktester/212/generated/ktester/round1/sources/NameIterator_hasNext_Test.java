package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_hasNext_Test {

    @Test
    @DisplayName("hasNext() returns true when iterator is at the start of a non‑empty name")
    void hasNextAtStart() {
        NameIterator iterator = new NameIterator("foo.bar");
        assertTrue(iterator.hasNext(), "Iterator should have a next element at the start");
    }

    @Test
    @DisplayName("hasNext() returns false after iterating past the last segment")
    void hasNextAfterExhaustion() {
        NameIterator iterator = new NameIterator("foo.bar");
        // Move to first segment
        // now positioned at the '.' after "foo"
        iterator.next();
        // Move to second segment
        // now positioned at the end of the string
        iterator.next();
        assertFalse(iterator.hasNext(), "Iterator should report no next element after the last segment");
    }

    @Test
    @DisplayName("hasNext() returns false when iterator is created with startAtEnd = true")
    void hasNextWhenStartedAtEnd() {
        NameIterator iterator = new NameIterator("foo.bar", true);
        assertFalse(iterator.hasNext(), "Iterator started at the end must report no next element");
    }

    @Test
    @DisplayName("hasNext() works correctly with an empty name")
    void hasNextWithEmptyName() {
        NameIterator iterator = new NameIterator("");
        // According to the implementation, pos = -1 and length = 0, so -1 < 0 => true
        assertTrue(iterator.hasNext(), "Empty name iterator should report true (pos = -1 < length = 0)");
        // Consuming the (non‑existent) segment should move to the end
        iterator.next();
        assertFalse(iterator.hasNext(), "After calling next() once, iterator should report no next element");
    }

    @Test
    @DisplayName("hasNext() with a custom position placed on a delimiter")
    void hasNextWithDelimiterPosition() {
        // Position 3 is the '.' in "foo.bar"
        NameIterator iterator = new NameIterator("foo.bar", 3);
        assertTrue(iterator.hasNext(), "Iterator positioned on a delimiter should still have a next segment");
        // Advance to the next segment and verify the state
        // moves past the delimiter
        iterator.next();
        assertEquals("bar", iterator.getNextSegment(), "Next segment after the delimiter should be 'bar'");
        assertFalse(iterator.hasNext(), "After consuming the last segment, hasNext() must be false");
    }

    @Test
    @DisplayName("hasNext() returns false when position equals the name length")
    void hasNextWhenPosEqualsLength() {
        // name length is 6
        NameIterator iterator = new NameIterator("single", 6);
        assertFalse(iterator.hasNext(), "Iterator positioned at the very end must report no next element");
    }

    @Test
    @DisplayName("hasNext() throws NullPointerException when the iterator is constructed with a null name")
    void hasNext_nullName() {
        NameIterator iterator = new NameIterator(null);
        assertThrows(NullPointerException.class, iterator::hasNext, "Calling hasNext() on an iterator with a null name should throw NullPointerException");
    }
}
