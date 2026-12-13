package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_appendTo_22_STest {

    @Test
    public void testAppendTo() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // First element
        assertTrue("Iterator should have a first element", iterator.hasNext());
        String first = iterator.next();
        assertEquals("first", first);
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("first", sb.toString());

        // Second element
        assertTrue("Iterator should have a second element", iterator.hasNext());
        String second = iterator.next();
        assertEquals("second", second);
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("second", sb.toString());

        // Third element
        assertTrue("Iterator should have a third element", iterator.hasNext());
        String third = iterator.next();
        assertEquals("third", third);
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("third", sb.toString());

        // No more elements – appendTo should not modify the builder
        assertFalse("Iterator should be exhausted", iterator.hasNext());
        sb.setLength(0);
        iterator.appendTo(sb);
        assertEquals("Builder should remain empty after iterator is exhausted", "", sb.toString());
    }
}
