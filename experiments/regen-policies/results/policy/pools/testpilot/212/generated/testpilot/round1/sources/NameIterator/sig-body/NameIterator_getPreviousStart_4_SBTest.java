package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_SBTest {

    @Test
    public void testGetPreviousStart() {
        // Case 1: a name with multiple segments separated by '.'.
        // Expected start index is the character after the last delimiter.
        NameIterator iteratorMulti = new NameIterator("a.b.c");
        int startMulti = iteratorMulti.getPreviousStart();
        // "a.b.c" -> indices: 0:a, 1:., 2:b, 3:., 4:c
        // The start of the last segment ("c") is index 4.
        assertEquals("Incorrect start index for multi‑segment name", 4, startMulti);

        // Case 2: a name with a single segment (no delimiters).
        // Expected start index is 0 (the beginning of the string).
        NameIterator iteratorSingle = new NameIterator("abc");
        int startSingle = iteratorSingle.getPreviousStart();
        assertEquals("Incorrect start index for single‑segment name", 0, startSingle);
    }
}
