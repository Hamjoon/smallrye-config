package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_SBTest {

    @Test
    public void testGetPreviousStart() {
        // Create an iterator for a simple dotted name
        NameIterator it = new NameIterator("a.b.c");
        String source = "a.b.c";

        // First segment: "a"
        assertTrue(it.hasNext());
        it.next();                                   // move to first segment
        assertEquals("a", source.substring(it.getStart(), it.getEnd()));
        // There is no previous segment before the first one
        assertEquals(-1, it.getPreviousStart());

        // Second segment: "b"
        assertTrue(it.hasNext());
        it.next();                                   // move to second segment
        assertEquals("b", source.substring(it.getStart(), it.getEnd()));
        // The previous segment ("a") starts at index 0
        assertEquals(0, it.getPreviousStart());

        // Third segment: "c"
        assertTrue(it.hasNext());
        it.next();                                   // move to third segment
        assertEquals("c", source.substring(it.getStart(), it.getEnd()));
        // The previous segment ("b") starts at index 2
        assertEquals(2, it.getPreviousStart());
    }
}
