package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_SBTest {

    @Test
    public void testGetPreviousStart() {
        // Create an iterator for a simple dotted name
        NameIterator it = new NameIterator("a.b.c");

        // First segment: "a"
        assertEquals("a", it.next());
        // There is no previous segment before the first one
        assertEquals(-1, it.getPreviousStart());

        // Second segment: "b"
        assertEquals("b", it.next());
        // The previous segment ("a") starts at index 0
        assertEquals(0, it.getPreviousStart());

        // Third segment: "c"
        assertEquals("c", it.next());
        // The previous segment ("b") starts at index 2
        assertEquals(2, it.getPreviousStart());
    }
}
