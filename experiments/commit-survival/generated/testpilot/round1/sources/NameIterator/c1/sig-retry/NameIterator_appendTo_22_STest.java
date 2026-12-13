package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_appendTo_22_STest {

    @Test
    public void testAppendTo() {
        // Test a simple dotted name
        NameIterator it = new NameIterator("a.b.c");
        StringBuilder sb = new StringBuilder();

        // First segment
        assertTrue(it.hasNext());
        it.next();
        it.appendTo(sb);
        assertEquals("a", sb.toString());

        // Move to second segment
        assertTrue(it.hasNext());
        it.next();
        sb.setLength(0);
        it.appendTo(sb);
        assertEquals("b", sb.toString());

        // Move to third segment
        assertTrue(it.hasNext());
        it.next();
        sb.setLength(0);
        it.appendTo(sb);
        assertEquals("c", sb.toString());

        // No more segments
        assertFalse(it.hasNext());

        // Test a name without any separator
        NameIterator single = new NameIterator("single");
        sb.setLength(0);
        assertTrue(single.hasNext());
        single.next();
        single.appendTo(sb);
        assertEquals("single", sb.toString());
        assertFalse(single.hasNext());
    }
}
