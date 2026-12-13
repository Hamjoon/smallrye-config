package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_SBTest {

    @Test
    public void testGetNextSegment() {
        // Test a typical dotted name with several segments
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // first segment
        StringBuilder sb1 = new StringBuilder();
        iterator.getNextSegment(sb1);
        assertEquals("alpha", sb1.toString());

        // second segment
        StringBuilder sb2 = new StringBuilder();
        iterator.getNextSegment(sb2);
        assertEquals("beta", sb2.toString());

        // third (last) segment
        StringBuilder sb3 = new StringBuilder();
        iterator.getNextSegment(sb3);
        assertEquals("gamma", sb3.toString());

        // after the last segment there is nothing left – the builder should stay empty
        StringBuilder sb4 = new StringBuilder();
        iterator.getNextSegment(sb4);
        assertEquals("", sb4.toString());

        // Test a name without any delimiter – the whole name should be returned as a single segment
        NameIterator single = new NameIterator("single");
        StringBuilder sbSingle1 = new StringBuilder();
        single.getNextSegment(sbSingle1);
        assertEquals("single", sbSingle1.toString());

        // Subsequent call should yield an empty segment
        StringBuilder sbSingle2 = new StringBuilder();
        single.getNextSegment(sbSingle2);
        assertEquals("", sbSingle2.toString());

        // Test an empty name – the method should simply return the (still empty) builder
        NameIterator empty = new NameIterator("");
        StringBuilder sbEmpty = new StringBuilder();
        empty.getNextSegment(sbEmpty);
        assertEquals("", sbEmpty.toString());
    }
}
