package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasNext_15_STest {

    @Test
    public void testHasNext() {
        // Normal case: a dotted name with two parts
        NameIterator it = new NameIterator("foo.bar");
        // Before any iteration there is a next element
        assertTrue("hasNext() should be true before first next()", it.hasNext());
        // Consume the first part
        assertEquals("foo", it.next());
        // Still a next element (the second part)
        assertTrue("hasNext() should be true after first next()", it.hasNext());
        // Consume the second part
        assertEquals("bar", it.next());
        // No more parts left
        assertFalse("hasNext() should be false after consuming all parts", it.hasNext());

        // Edge case: empty name – the iterator returns a single empty segment
        NameIterator emptyIt = new NameIterator("");
        // The iterator should report a next element (the empty segment)
        assertTrue("hasNext() should be true for an empty name", emptyIt.hasNext());
        // The next element should be the empty string
        assertEquals("The only segment of an empty name should be an empty string", "", emptyIt.next());
        // After consuming the empty segment there are no more elements
        assertFalse("hasNext() should be false after consuming the empty segment", emptyIt.hasNext());

        // Single‑segment name – hasNext() true once, then false
        NameIterator singleIt = new NameIterator("single");
        assertTrue("hasNext() should be true for a single‑segment name", singleIt.hasNext());
        assertEquals("single", singleIt.next());
        assertFalse("hasNext() should be false after the only segment is consumed", singleIt.hasNext());
    }
}
