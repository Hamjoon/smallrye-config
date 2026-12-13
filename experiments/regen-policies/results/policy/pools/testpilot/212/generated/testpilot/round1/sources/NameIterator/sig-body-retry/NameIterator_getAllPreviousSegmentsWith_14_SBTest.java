package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegmentsWith_14_SBTest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // Case 1: name contains at least one dot.
        // Move the iterator to the last segment ("c") so that the
        // "previous segments" are the ones before it ("a.b").
        NameIterator iteratorWithDots = new NameIterator("a.b.c");
        // advance through all three segments
        iteratorWithDots.next(); // "a"
        iteratorWithDots.next(); // "b"
        iteratorWithDots.next(); // "c"
        String resultWithDots = iteratorWithDots.getAllPreviousSegmentsWith("suffix");
        // Expected: everything before the last dot ("a.b") + "." + suffix
        assertEquals("a.b.suffix", resultWithDots);

        // Case 2: name contains no dot.
        // Even though there is only one segment, we still need to advance
        // the iterator to that segment before asking for previous parts.
        NameIterator iteratorWithoutDots = new NameIterator("abc");
        iteratorWithoutDots.next(); // "abc"
        String resultWithoutDots = iteratorWithoutDots.getAllPreviousSegmentsWith("suffix");
        // Expected: just the suffix because there is no previous segment
        assertEquals("suffix", resultWithoutDots);
    }
}
