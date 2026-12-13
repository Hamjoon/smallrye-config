package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_8_STest {

    @Test
    public void testGetNextSegment() {
        // Simple dotted name
        NameIterator simple = new NameIterator("alpha.beta.gamma");
        assertEquals("alpha", simple.getNextSegment());
        simple.next(); // advance to the next segment
        assertEquals("beta", simple.getNextSegment());
        simple.next();
        assertEquals("gamma", simple.getNextSegment());
        simple.next();
        assertNull(simple.getNextSegment());

        // Name containing an array index
        NameIterator withArray = new NameIterator("list[2].item");
        assertEquals("list[2]", withArray.getNextSegment());
        withArray.next(); // advance
        assertEquals("item", withArray.getNextSegment());
        withArray.next();
        assertNull(withArray.getNextSegment());

        // Single‑segment name
        NameIterator single = new NameIterator("singleton");
        assertEquals("singleton", single.getNextSegment());
        single.next(); // advance
        assertNull(single.getNextSegment());

        // Empty name – should immediately return null
        NameIterator empty = new NameIterator("");
        assertNull(empty.getNextSegment());
    }
}
