package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_SBTest {

    @Test
    public void testGetNextSegment() {
        // Test a typical dotted name with several segments
        NameIterator iterator = new NameIterator("alpha.beta.gamma");
        StringBuilder sb = new StringBuilder();

        // first segment
        iterator.getNextSegment(sb);
        assertEquals("alpha", sb.toString());

        // second segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("beta", sb.toString());

        // third (last) segment
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("gamma", sb.toString());

        // after the last segment there is nothing left – the builder should stay empty
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("", sb.toString());

        // Test a name without any delimiter – the whole name should be returned as a single segment
        NameIterator single = new NameIterator("single");
        sb.setLength(0);
        single.getNextSegment(sb);
        assertEquals("single", sb.toString());

        // Subsequent call should yield an empty segment
        sb.setLength(0);
        single.getNextSegment(sb);
        assertEquals("", sb.toString());

        // Test an empty name – the method should simply return the (still empty) builder
        NameIterator empty = new NameIterator("");
        sb.setLength(0);
        empty.getNextSegment(sb);
        assertEquals("", sb.toString());
    }
}
