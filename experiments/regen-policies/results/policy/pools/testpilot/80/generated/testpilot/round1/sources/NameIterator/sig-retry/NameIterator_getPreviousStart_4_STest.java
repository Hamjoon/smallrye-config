package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_STest {

    @Test
    public void testGetPreviousStart() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("a.b.c");

        // First token
        it.next();                                   // advance to first token
        String first = it.getPrevious();             // retrieve the token value
        assertEquals("a", first);
        // The start index of the first token should be 0
        assertEquals(0, it.getPreviousStart());

        // Second token
        it.next();                                   // advance to second token
        String second = it.getPrevious();            // retrieve the token value
        assertEquals("b", second);
        // The start index of the second token should be 2 (after "a.")
        assertEquals(2, it.getPreviousStart());

        // Third token
        it.next();                                   // advance to third token
        String third = it.getPrevious();             // retrieve the token value
        assertEquals("c", third);
        // The start index of the third token should be 4 (after "a.b.")
        assertEquals(4, it.getPreviousStart());

        // After the last token the iterator is exhausted; the previous start
        // should still point to the start of the last token.
        assertFalse(it.hasNext());
        assertEquals(4, it.getPreviousStart());
    }
}
