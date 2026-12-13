package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_STest {

    @Test
    public void testToString() {
        // Create a NameIterator with a dotted name
        NameIterator iterator = new NameIterator("a.b.c");

        // The initial toString should return the full name prefixed with the current‑segment marker
        assertEquals("*a.b.c", iterator.toString());

        // After moving to the next segment, toString should return the remaining part prefixed with the marker
        iterator.next();
        assertEquals("*b.c", iterator.toString());

        // Move again and verify the remaining part
        iterator.next();
        assertEquals("*c", iterator.toString());

        // After the last segment, toString should be empty (no remaining name)
        iterator.next();
        assertEquals("", iterator.toString());

        // Ensure that hasNext is now false
        assertFalse(iterator.hasNext());
    }
}
