package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_SBTest {

    @Test
    public void testGetPreviousStart() {
        // Case 1: a name with multiple segments separated by '.'.
        // Move the iterator to the end of the name so that a previous segment exists.
        NameIterator iteratorMulti = new NameIterator("a.b.c");
        while (iteratorMulti.hasNext()) {
            iteratorMulti.next(); // advance to the next segment until the iterator is exhausted
        }
        // At this point the iterator is positioned *after* the last segment.
        // getPreviousStart() should return the start index of the last segment ("c").
        int startMulti = iteratorMulti.getPreviousStart();
        // "a.b.c" -> indices: 0:a, 1:., 2:b, 3:., 4:c
        // The start of the last segment ("c") is index 4.
        assertEquals("Incorrect start index for multi‑segment name", 4, startMulti);

        // Case 2: a name with a single segment (no delimiters).
        // Advance once so that a previous segment (the only segment) exists.
        NameIterator iteratorSingle = new NameIterator("abc");
        assertTrue("Iterator should have a next element for a single‑segment name", iteratorSingle.hasNext());
        iteratorSingle.next(); // move to the only segment
        int startSingle = iteratorSingle.getPreviousStart();
        // The start of the only segment is index 0.
        assertEquals("Incorrect start index for single‑segment name", 0, startSingle);
    }
}
