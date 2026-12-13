package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_STest {

    @Test
    public void testGetNextEnd() {
        // Simple dotted name
        NameIterator it = new NameIterator("foo.bar");
        // First segment ends at the dot (index 3)
        assertEquals(3, it.getNextEnd());
        // Advance to the next segment
        it.next();
        // Second segment ends at the end of the string (index 7)
        assertEquals(7, it.getNextEnd());

        // Name without any separator – the end is the length of the string
        NameIterator it2 = new NameIterator("foobar");
        assertEquals(6, it2.getNextEnd());

        // Name with multiple separators
        NameIterator it3 = new NameIterator("a.b.c");
        // 'a' ends at index 1
        assertEquals(1, it3.getNextEnd());
        it3.next();
        // 'b' ends at index 3
        assertEquals(3, it3.getNextEnd());
        it3.next();
        // 'c' ends at the end of the string (index 5)
        assertEquals(5, it3.getNextEnd());
    }
}
