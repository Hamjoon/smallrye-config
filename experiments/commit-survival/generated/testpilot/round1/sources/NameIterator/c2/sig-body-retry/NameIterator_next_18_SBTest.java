package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_next_18_SBTest {

    @Test
    public void testNext() {
        // Advance by multiple segments and verify the final segment
        NameIterator it = new NameIterator("first.second.third");
        it.next(2); // should skip "first" and "second"
        assertEquals("third", it.getSegment());
        assertFalse(it.hasNext());

        // Advancing by zero segments must leave the iterator unchanged
        NameIterator itZero = new NameIterator("alpha.beta");
        itZero.next(0); // no movement
        assertEquals("alpha", itZero.getSegment());
        itZero.next(); // move to the next segment
        assertEquals("beta", itZero.getSegment());
        assertFalse(itZero.hasNext());
    }
}
