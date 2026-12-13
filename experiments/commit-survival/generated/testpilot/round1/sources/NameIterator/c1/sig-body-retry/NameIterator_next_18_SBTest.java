package io.smallrye.config;

import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class NameIterator_next_18_SBTest {

    @Test
    public void testNext() {
        // ----- basic forward skipping -----
        NameIterator it = NameIterator.of("a.b.c.d");

        // first element should be "a"
        assertTrue(it.hasNext());
        assertEquals("a", it.get());

        // advance to the next element ("b")
        it.next();

        // skip the next two elements ("c" and the element after "c")
        // (we are currently on "b", so next(2) lands on "d")
        it.next(2);

        // the current element now must be "d"
        assertTrue(it.hasNext());
        assertEquals("d", it.get());

        // move past the last element
        it.next();

        // iterator should be exhausted
        assertFalse(it.hasNext());

        // calling next() when exhausted must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // ----- next(0) must be a no‑op -----
        NameIterator itZero = NameIterator.of("x.y");

        // calling next(0) should not advance the iterator
        itZero.next(0);
        // first element should still be "x"
        assertTrue(itZero.hasNext());
        assertEquals("x", itZero.get());

        // advance to the next element and verify it is "y"
        itZero.next();
        assertTrue(itZero.hasNext());
        assertEquals("y", itZero.get());

        // move past the last element
        itZero.next();
        assertFalse(itZero.hasNext());

        // ----- next(int) beyond the remaining elements should propagate NoSuchElementException -----
        NameIterator itOverflow = NameIterator.of("p.q");

        // first element should be "p"
        assertTrue(itOverflow.hasNext());
        assertEquals("p", itOverflow.get());

        // advance to the next element ("q")
        itOverflow.next();

        // now only "q" remains; calling next(2) should attempt to skip two elements and fail on the second
        try {
            itOverflow.next(2);
            fail("Expected NoSuchElementException when next(int) exceeds remaining elements");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
