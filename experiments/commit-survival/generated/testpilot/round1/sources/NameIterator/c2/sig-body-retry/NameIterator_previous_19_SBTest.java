package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previous_19_SBTest {

    @Test
    public void testPrevious() {
        // Create an iterator over a simple dotted name
        NameIterator it = new NameIterator("a.b.c");

        // Move forward two tokens: "a" and "b"
        assertTrue(it.hasNext());
        it.next();                     // advance to "a"
        assertEquals("a", it.getToken());

        assertTrue(it.hasNext());
        it.next();                     // advance to "b"
        assertEquals("b", it.getToken());

        // Call previous() once – iterator should now be positioned before "b"
        it.previous();

        // The next token should be "b" again
        assertTrue(it.hasNext());
        it.next();                     // advance to "b" again
        assertEquals("b", it.getToken());

        // Call previous() twice – first moves before "b", second moves before "a"
        it.previous(); // before "b"
        it.previous(); // before "a"

        // The next token should now be the first token "a"
        assertTrue(it.hasNext());
        it.next();                     // advance to "a"
        assertEquals("a", it.getToken());
    }
}
