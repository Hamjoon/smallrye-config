package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_SBTest {

    @Test
    public void testGetNextEnd() {
        // The name "ab.c" has a segment delimiter ('.') at index 2 (0‑based)
        NameIterator iterator = new NameIterator("ab.c");

        // Execute the method under test
        int end = iterator.getNextEnd();

        // Verify that the method correctly identified the delimiter at position 2
        assertEquals(2, end);
    }
}
