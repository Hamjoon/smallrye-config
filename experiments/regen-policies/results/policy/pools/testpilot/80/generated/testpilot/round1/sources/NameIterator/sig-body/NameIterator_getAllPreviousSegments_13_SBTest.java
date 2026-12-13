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

        // After first segment ("a") – position is 0, still no previous characters
        it.next();
        assertEquals("", it.getAllPreviousSegments());

        // After second segment ("b") – position is at the start of "b" (index 2)
        it.next();
        assertEquals("a.", it.getAllPreviousSegments());

        // After third segment ("c") – position is at the start of "c" (index 4)
        it.next();
        assertEquals("a.b.", it.getAllPreviousSegments());

        // Edge case: a name without any separator
        NameIterator single = new NameIterator("single");
        assertEquals("", single.getAllPreviousSegments()); // initial state
        single.next(); // only one segment
        assertEquals("", single.getAllPreviousSegments()); // still no previous segment
    }
}
