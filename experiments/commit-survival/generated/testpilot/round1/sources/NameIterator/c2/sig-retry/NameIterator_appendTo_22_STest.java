package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_appendTo_22_STest {

    @Test
    public void testAppendTo() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("first.second.third");
        StringBuilder sb = new StringBuilder();

        // First element
        assertTrue("Iterator should have a first element", iterator.hasNext());
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("first", sb.toString());
        iterator.next();

        // Second element
        assertTrue("Iterator should have a second element", iterator.hasNext());
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("second", sb.toString());
        iterator.next();

        // Third element
        assertTrue("Iterator should have a third element", iterator.hasNext());
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("third", sb.toString());
        iterator.next();

        // No more elements – appendTo should not modify the builder
        assertFalse("Iterator should be exhausted", iterator.hasNext());
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("Builder should remain empty after iterator is exhausted", "", sb.toString());
    }
}
