package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_STest {

    @Test
    public void testGetNextEnd() {
        // Test a complex name with dots and brackets
        NameIterator it = new NameIterator("foo.bar[0]");
        // first segment "foo"
        int start1 = it.getNextStart();
        assertEquals(0, start1);
        int end1 = it.getNextEnd();
        assertEquals(3, end1);
        assertEquals("foo", "foo.bar[0]".substring(start1, end1));

        // second segment "bar"
        int start2 = it.getNextStart();
        assertEquals(4, start2);
        int end2 = it.getNextEnd();
        assertEquals(7, end2);
        assertEquals("bar", "foo.bar[0]".substring(start2, end2));

        // third segment "0"
        int start3 = it.getNextStart();
        assertEquals(8, start3);
        int end3 = it.getNextEnd();
        assertEquals(9, end3);
        assertEquals("0", "foo.bar[0]".substring(start3, end3));

        // No more segments
        assertFalse(it.hasNext());

        // Test a simple name without any delimiters
        NameIterator simpleIt = new NameIterator("single");
        int simpleStart = simpleIt.getNextStart();
        assertEquals(0, simpleStart);
        int simpleEnd = simpleIt.getNextEnd();
        assertEquals(6, simpleEnd);
        assertEquals("single", "single".substring(simpleStart, simpleEnd));
        assertFalse(simpleIt.hasNext());
    }
}
