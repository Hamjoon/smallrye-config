package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegments_13_SBTest {

    @Test
    public void testGetAllPreviousSegments() {
        // Simple dotted name
        NameIterator it = new NameIterator("a.b.c");

        // Before any call to next() the iterator is positioned at -1 → empty string
        assertEquals("", it.getAllPreviousSegments());

        // After first segment ("a") – position is 0, the first segment is now part of the "previous" view
        it.next();
        assertEquals("a", it.getAllPreviousSegments());

        // After second segment ("b") – position is at the start of "b"
        it.next();
        assertEquals("a.b", it.getAllPreviousSegments());

        // After third segment ("c") – position is at the start of "c"
        it.next();
        assertEquals("a.b.c", it.getAllPreviousSegments());

        // Edge case: a name without any separator
        NameIterator single = new NameIterator("single");
        assertEquals("", single.getAllPreviousSegments()); // initial state
        single.next(); // only one segment
        assertEquals("single", single.getAllPreviousSegments()); // the whole name becomes the previous segment
    }
}
