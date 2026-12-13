package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_STest {

    @Test
    public void testGetNextSegment() {
        // Simple dotted name
        NameIterator it = new NameIterator("alpha.beta.gamma");
        StringBuilder sb = new StringBuilder();

        // first segment
        assertEquals("alpha", it.getNextSegment(sb).toString());
        // builder should contain only the current segment
        assertEquals("alpha", sb.toString());

        // second segment – same builder instance must be cleared before reuse
        assertEquals("beta", it.getNextSegment(sb).toString());
        assertEquals("beta", sb.toString());

        // third segment
        assertEquals("gamma", it.getNextSegment(sb).toString());
        assertEquals("gamma", sb.toString());

        // no more segments – should return null and leave builder untouched
        assertNull(it.getNextSegment(sb));
        assertEquals("gamma", sb.toString());

        // Name containing an indexed segment
        NameIterator it2 = new NameIterator("list[0].value");
        StringBuilder sb2 = new StringBuilder();

        assertEquals("list[0]", it2.getNextSegment(sb2).toString());
        assertEquals("list[0]", sb2.toString());

        assertEquals("value", it2.getNextSegment(sb2).toString());
        assertEquals("value", sb2.toString());

        assertNull(it2.getNextSegment(sb2));
    }
}
