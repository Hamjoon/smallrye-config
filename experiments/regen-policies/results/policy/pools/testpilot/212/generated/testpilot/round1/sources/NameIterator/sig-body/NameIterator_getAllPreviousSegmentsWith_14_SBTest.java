package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegmentsWith_14_SBTest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // Case 1: name contains at least one dot, getPosition() should be >= 0
        NameIterator iteratorWithDots = new NameIterator("a.b.c");
        String resultWithDots = iteratorWithDots.getAllPreviousSegmentsWith("suffix");
        // Expected: everything before the last dot ("a.b") + "." + suffix
        assertEquals("a.b.suffix", resultWithDots);

        // Case 2: name contains no dot, getPosition() should be -1
        NameIterator iteratorWithoutDots = new NameIterator("abc");
        String resultWithoutDots = iteratorWithoutDots.getAllPreviousSegmentsWith("suffix");
        // Expected: just the suffix because there is no previous segment
        assertEquals("suffix", resultWithoutDots);
    }
}
