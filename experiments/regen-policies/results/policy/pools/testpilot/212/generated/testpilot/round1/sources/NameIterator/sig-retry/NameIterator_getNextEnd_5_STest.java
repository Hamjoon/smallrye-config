package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_STest {

    @Test
    public void testIteration() {
        // Test a complex name with dots and brackets
        NameIterator it = new NameIterator("foo.bar[0]");

        // first segment "foo"
        assertTrue(it.hasNext());
        assertEquals("foo", it.next());

        // second segment "bar"
        assertTrue(it.hasNext());
        assertEquals("bar", it.next());

        // third segment "0"
        assertTrue(it.hasNext());
        assertEquals("0", it.next());

        // No more segments
        assertFalse(it.hasNext());

        // Test a simple name without any delimiters
        NameIterator simpleIt = new NameIterator("single");
        assertTrue(simpleIt.hasNext());
        assertEquals("single", simpleIt.next());
        assertFalse(simpleIt.hasNext());
    }
}
