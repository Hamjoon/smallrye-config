package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class NameIterator_next_18_SBTest {

    @Test
    public void testNext() {
        // ----- basic forward skipping -----
        NameIterator it = NameIterator.of("a.b.c.d");

        // first element should be "a"
        assertEquals("a", it.next());

        // skip the next two elements ("b" and "c")
        it.next(2);

        // the next element now must be "d"
        assertEquals("d", it.next());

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
        assertEquals("x", itZero.next());
        // next element should be "y"
        assertEquals("y", itZero.next());
        // now exhausted
        assertFalse(itZero.hasNext());

        // ----- next(int) beyond the remaining elements should propagate NoSuchElementException -----
        NameIterator itOverflow = NameIterator.of("p.q");
        // advance one element normally
        assertEquals("p", itOverflow.next());
        // now only "q" remains; calling next(2) should attempt to skip two elements and fail on the second
        try {
            itOverflow.next(2);
            fail("Expected NoSuchElementException when next(int) exceeds remaining elements");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
